package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * «Зов тьмы»: Сердца горы вне инвентаря (сундуки, бочки, рамки, на земле, вагонетки с сундуком) бьются — мобы их слышат.
 * <ul>
 *   <li>Реестр складов на мир (SavedData tldb_heart_stashes): раз в 30 с чанки в 4 чанках от игроков пересчитываются;
 *       склады в выгруженных чанках помнятся с последнего пересчёта. Бочки тайников горы не считаются.</li>
 *   <li>Сердца считаются вместе, если склады ближе {@value #CLUSTER} блоков друг к другу: разнести по сундукам рядом
 *       не поможет.</li>
 *   <li>Каждое Сердце склада тихо бьётся вразнобой (в среднем раз в 10 с). Раз в 90 с каждый склад в 128 блоках от игрока бьётся громко (слышат все) — это
 *       зов: враждебные мобы без цели в 24 блоках за одно Сердце (+12 за каждое следующее, до 96) сами идут к складу
 *       60 с. Не через Attract to Sound: его звук глушат блоки, и на него мобы не шли.</li>
 * </ul>
 * В лог (dev): «склад сердец: …». Проверка (dev): /function tldb_testkit:heart_call — позвать сейчас, враждебные в радиусе подсвечиваются.
 */
public final class HeartStashes extends SavedData {
    private static final int CLUSTER = 512, SCAN_CHUNKS = 4, NEAR = 128;
    private static final String NAME = "tldb_heart_stashes";
    public static final String DEBUG_TAG = "tldb.dbg_heart_call";
    /** Сколько мобы идут на зов (60 с) и с какой скоростью. */
    private static final int PULL_TICKS = 60 * 20;
    private static final double PULL_SPEED = 1.15;
    /** Моб → {склад (BlockPos.asLong), до какого тика идёт}. */
    private static final Map<Mob, long[]> PULLED = new java.util.WeakHashMap<>();
    private final Map<Long, Integer> stashes = new HashMap<>();

    private static HeartStashes get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(HeartStashes::new, HeartStashes::load, null), NAME);
    }

    private static HeartStashes load(CompoundTag tag, HolderLookup.Provider registries) {
        HeartStashes d = new HeartStashes();
        long[] pos = tag.getLongArray("pos");
        int[] n = tag.getIntArray("n");
        for (int i = 0; i < Math.min(pos.length, n.length); i++) d.stashes.put(pos[i], n[i]);
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        long[] pos = new long[stashes.size()];
        int[] n = new int[stashes.size()];
        int i = 0;
        for (var e : stashes.entrySet()) { pos[i] = e.getKey(); n[i] = e.getValue(); i++; }
        tag.putLongArray("pos", pos);
        tag.putIntArray("n", n);
        return tag;
    }

    /** Реестр складов мира (живой; изменения сохраняются) — для модуля HeartDetonation. */
    static Map<Long, Integer> stashes(ServerLevel level) {
        HeartStashes d = get(level);
        d.setDirty();
        return d.stashes;
    }

    /** Из ServerLevel.tick. */
    public static void tick(ServerLevel level) {
        long t = level.getGameTime();
        if (t % 600 == 305) scan(level);
        if (t % 1800 == 905) call(level, false);
        if (t % 10 == 5) beat(level);
        if (t % 40 == 25) keepPulling(level);
        if (t % 10 == 5) for (ServerPlayer p : level.players())
            if (p.getTags().contains(DEBUG_TAG)) {
                // /function tldb_testkit:heart_call (dev): пересчитать склады и позвать тьму сейчас, с подсветкой.
                p.removeTag(DEBUG_TAG);
                scan(level);
                call(level, true);
                break;
            }
    }

    /** Враждебный моб без цели, который может пойти на зов (не Cave Dweller, не боссы, не напуганный рогом). */
    private static boolean pullable(Mob m) {
        return m.isAlive() && m instanceof PathfinderMob && m instanceof net.minecraft.world.entity.monster.Enemy
                && m.getTarget() == null && !(m instanceof pt.gif.cave_dweller.entity.CaveDwellerEntity)
                && !(m instanceof net.minecraft.world.entity.monster.warden.Warden)
                && !m.getType().is(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES) && !GuardHorn.isFeared(m);
    }

    /**
     * Раз в 2 с: идущие на зов продолжают путь (свои цели — бродить, идти на звук — его сбивают). Отпускаем, когда
     * пришли (3 блока), нашли цель, напуганы рогом или прошло 60 с. У стены дома — стоят у стены: копают только шахтёры.
     */
    private static void keepPulling(ServerLevel level) {
        if (PULLED.isEmpty()) return;
        long now = level.getGameTime();
        synchronized (PULLED) {
            PULLED.entrySet().removeIf(e -> {
                Mob m = e.getKey();
                BlockPos to = BlockPos.of(e.getValue()[0]);
                if (m.level() != level || now > e.getValue()[1] || !m.isAlive() || m.getTarget() != null || GuardHorn.isFeared(m)
                        || m.blockPosition().distSqr(to) <= 9) return true;
                if (m.getNavigation().isDone()) m.getNavigation().moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, PULL_SPEED);
                return false;
            });
        }
    }

    private static void scan(ServerLevel level) {
        if (level.players().isEmpty()) return;
        HeartStashes d = get(level);
        Set<Long> chunks = new HashSet<>();
        Map<Long, Integer> found = new HashMap<>();
        for (ServerPlayer p : level.players()) {
            ChunkPos c = p.chunkPosition();
            for (int dx = -SCAN_CHUNKS; dx <= SCAN_CHUNKS; dx++)
                for (int dz = -SCAN_CHUNKS; dz <= SCAN_CHUNKS; dz++) {
                    LevelChunk ch = level.getChunkSource().getChunkNow(c.x + dx, c.z + dz);
                    if (ch == null || !chunks.add(ch.getPos().toLong())) continue;
                    for (BlockEntity be : ch.getBlockEntities().values()) {
                        if (!(be instanceof Container box)) continue;
                        if (be instanceof RandomizableContainer r && r.getLootTable() != null) continue;
                        int n = 0;
                        for (int i = 0; i < box.getContainerSize(); i++) n += MountainHeart.count(box.getItem(i));
                        if (n > 0 && !MountainHeart.inCache(level, be.getBlockPos())) found.merge(be.getBlockPos().asLong(), n, Integer::sum);
                    }
                }
            int r = SCAN_CHUNKS * 16 + 16;
            for (Entity e : level.getEntities((Entity) null, new AABB(p.blockPosition()).inflate(r), e -> !(e instanceof Player))) {
                int n = 0;
                if (e instanceof ItemFrame f) n = MountainHeart.count(f.getItem());
                else if (e instanceof ItemEntity it) n = MountainHeart.count(it.getItem());
                else if (e instanceof Container box) for (int i = 0; i < box.getContainerSize(); i++) n += MountainHeart.count(box.getItem(i));
                if (n > 0) found.merge(e.blockPosition().asLong(), n, Integer::sum);
            }
        }
        boolean changed = d.stashes.keySet().removeIf(k -> chunks.contains(ChunkPos.asLong(BlockPos.of(k))));
        found.keySet().removeIf(k -> !chunks.contains(ChunkPos.asLong(BlockPos.of(k))));
        if (!found.isEmpty() || changed) {
            d.stashes.putAll(found);
            d.setDirty();
        }
    }

    /** Сердец в складах ближе CLUSTER блоков (по горизонтали) к pos, включая его самого. */
    private int cluster(BlockPos pos) {
        int n = 0;
        for (var e : stashes.entrySet()) {
            BlockPos q = BlockPos.of(e.getKey());
            double dx = q.getX() - pos.getX(), dz = q.getZ() - pos.getZ();
            if (dx * dx + dz * dz <= (double) CLUSTER * CLUSTER) n += e.getValue();
        }
        return n;
    }

    /**
     * Каждое Сердце на складе бьётся само по себе, вразнобой: в среднем раз в 10 с, тихо (слышно ~10 блоков).
     * Чем больше Сердец, тем чаще и тревожнее (учитываются до 8 на склад). Только склады в 32 блоках от игрока.
     */
    private static void beat(ServerLevel level) {
        if (level.players().isEmpty()) return;
        HeartStashes d = get(level);
        for (var e : d.stashes.entrySet()) {
            BlockPos pos = BlockPos.of(e.getKey());
            if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) continue;
            boolean near = false;
            for (ServerPlayer p : level.players()) if (p.blockPosition().distSqr(pos) <= 32 * 32) { near = true; break; }
            if (!near) continue;
            for (int i = 0; i < Math.min(8, e.getValue()); i++)
                if (level.random.nextFloat() < 0.05F)
                    level.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS,
                            0.5F + level.random.nextFloat() * 0.2F, 0.45F + level.random.nextFloat() * 0.15F);
        }
    }

    private static void call(ServerLevel level, boolean debug) {
        if (level.players().isEmpty()) return;
        HeartStashes d = get(level);
        // Соседние склады (8 бл.) зовут как один — от самого полного. Иначе каждый сундук перехватывал тех же мобов.
        java.util.List<Long> heads = new java.util.ArrayList<>();
        d.stashes.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).forEach(e -> {
            BlockPos q = BlockPos.of(e.getKey());
            for (long h : heads) if (BlockPos.of(h).distSqr(q) <= 64) return;
            heads.add(e.getKey());
        });
        for (long k : heads) {
            BlockPos pos = BlockPos.of(k);
            if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) continue;
            boolean near = false;
            for (ServerPlayer p : level.players()) if (p.blockPosition().distSqr(pos) <= NEAR * NEAR) { near = true; break; }
            if (!near) continue;
            int n = d.cluster(pos);
            int range = Math.min(96, 24 + 12 * (n - 1));
            level.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 1.2F, 0.5F);
            int pulled = 0;
            for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(range),
                    m -> pullable(m) && m.blockPosition().distSqr(pos) <= (double) range * range)) {
                synchronized (PULLED) { PULLED.put(m, new long[]{k, level.getGameTime() + PULL_TICKS}); }
                m.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, PULL_SPEED);
                // Услышавшие откликаются голосом — по ним слышно, что тьма пошла на зов, а не бродит.
                if (level.random.nextInt(3) == 0) m.playAmbientSound();
                if (debug) m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, 20 * 20, 0));
                pulled++;
            }
            Dev.log(level.getServer(), "[tldb] склад сердец: {} у {}, вместе с соседними {}, зов на {} бл., пошли: {}",
                    d.stashes.get(k), pos.toShortString(), n, range, pulled);
            if (debug) {
                net.minecraft.network.chat.Component msg = net.minecraft.network.chat.Component.literal(
                        "[отладка] склад " + pos.toShortString() + ": Сердец " + d.stashes.get(k) + " (вместе с соседними " + n
                                + "), зов на " + range + " бл., пошли к складу: " + pulled + " — подсвечены 20 с")
                        .withStyle(net.minecraft.ChatFormatting.GOLD);
                for (ServerPlayer p : level.players()) if (p.blockPosition().distSqr(pos) <= NEAR * NEAR) p.sendSystemMessage(msg);
            }
        }
    }
}
