package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Модуль «Детонация скоплений Сердец» (отдельный, выключается без перезапуска:
 * {@code /scoreboard players set #heart_detonation tldb.modules 0}, включить — 1).
 * <ul>
 *   <li>Склад Сердец (см. {@link HeartStashes}; хранилища и рамки, не пол и не инвентарь игрока, не тайники горы),
 *       рядом с которым в {@value #RADIUS} блоках лежат вместе {@value #THRESHOLD}+ Сердец, «закипает» — пока рядом
 *       игрок (чанк загружен). Одно Сердце про запас — можно, два — уже нет.</li>
 *   <li>Нагнетание ~2 мин: по блокам вокруг расползаются трещины (как при ломании), из них летят угли, в воздухе пепел;
 *       Сердца в сундуке раскаляются, надпись «Скоро пробудится.»; их стук всё чаще и громче.</li>
 *   <li>Убрал Сердца ниже порога — успокаивается (трещины гаснут). Не убрал — взрыв силы крипера на каждом складе
 *       скопления (ломает блоки, по правилу mobGriefing). Сердца не гибнут — разлетаются по полу.
 *       После взрыва округа 5 мин не закипает.</li>
 * </ul>
 * Проверка (dev): /function tldb_testkit:heart_blast_fast — нагнетание в 10 раз быстрее и без тишины после взрыва
 * (повтор — выключить).
 */
public final class HeartDetonation {
    public static final int THRESHOLD = 2, RADIUS = 96;
    private static final int BUILD_TICKS = 120 * 20, COOLDOWN_TICKS = 5 * 60 * 20, MAX_CRACKS = 48;
    private static final float POWER = 3.0F;
    public static final String FAST_TAG = "tldb.dbg_heart_blast_fast";
    private static final CustomModelData ASLEEP = new CustomModelData(3), AWAKE = new CustomModelData(4);

    /** Склад (BlockPos.asLong) → нагнетание в тиках. */
    private static final Map<Long, Integer> HEAT = new HashMap<>();
    /** Склад → трещины вокруг него. */
    private static final Map<Long, Set<BlockPos>> CRACKS = new HashMap<>();
    /** Где недавно рвануло: позиция → до какого тика тишина. */
    private static final Map<Long, Long> CALM = new HashMap<>();

    private HeartDetonation() {}

    /** Модуль включён: табло tldb.modules, #heart_detonation ≠ 0 (нет записи — включён). */
    public static boolean enabled(ServerLevel level) {
        var sb = level.getServer().getScoreboard();
        Objective obj = sb.getObjective("tldb.modules");
        if (obj == null) return true;
        ReadOnlyScoreInfo s = sb.getPlayerScoreInfo(ScoreHolder.forNameOnly("#heart_detonation"), obj);
        return s == null || s.value() != 0;
    }

    /** Из ServerLevel.tick: раз в 0,5 с. */
    public static void tick(ServerLevel level) {
        long t = level.getGameTime();
        if (t % 10 != 7 || level.players().isEmpty()) return;
        boolean on = enabled(level);
        Map<Long, Integer> stashes = HeartStashes.stashes(level);
        if (!on) {
            if (!HEAT.isEmpty()) for (long k : new ArrayList<>(HEAT.keySet())) calmDown(level, k);
            return;
        }
        CALM.values().removeIf(until -> t > until);
        int step = 10;
        for (ServerPlayer p : level.players()) if (p.getTags().contains(FAST_TAG)) { step = 100; break; }

        // Живой пересчёт закипающих складов — чтобы убранные Сердца гасили нагнетание сразу, а не через 30 с.
        for (long k : new ArrayList<>(HEAT.keySet())) {
            BlockPos pos = BlockPos.of(k);
            if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) continue;
            int n = countAt(level, pos);
            if (n > 0) stashes.put(k, n);
            else stashes.remove(k);
        }

        Set<Long> hot = new HashSet<>();
        for (long k : stashes.keySet()) {
            BlockPos pos = BlockPos.of(k);
            if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) continue;
            if (step == 10 && calmHere(pos)) continue;
            boolean near = false;
            for (ServerPlayer p : level.players()) if (p.blockPosition().distSqr(pos) <= 128 * 128) { near = true; break; }
            if (near && around(stashes, pos) >= THRESHOLD) hot.add(k);
        }
        for (long k : new ArrayList<>(HEAT.keySet())) if (!hot.contains(k)) calmDown(level, k);

        List<Long> ready = new ArrayList<>();
        for (long k : hot) {
            int heat = HEAT.merge(k, step, Integer::sum);
            simmer(level, BlockPos.of(k), k, Math.min(1F, heat / (float) BUILD_TICKS), t);
            if (heat >= BUILD_TICKS) ready.add(k);
        }
        if (!ready.isEmpty()) {
            // Рвёт всё скопление разом: каждый закипевший склад в радиусе от готового.
            Set<Long> blast = new HashSet<>();
            for (long r : ready) for (long k : hot) if (BlockPos.of(k).distSqr(BlockPos.of(r)) <= (double) RADIUS * RADIUS) blast.add(k);
            for (long k : blast) detonate(level, k, t);
        }
    }

    private static boolean calmHere(BlockPos pos) {
        for (long c : CALM.keySet()) if (BlockPos.of(c).distSqr(pos) <= (double) RADIUS * RADIUS) return true;
        return false;
    }

    private static int around(Map<Long, Integer> stashes, BlockPos pos) {
        int n = 0;
        for (var e : stashes.entrySet()) if (BlockPos.of(e.getKey()).distSqr(pos) <= (double) RADIUS * RADIUS) n += e.getValue();
        return n;
    }

    /** Сердец в блоке-хранилище или на сущностях (рамка, вагонетка с сундуком) в этой точке. На полу — не считаются. */
    private static int countAt(ServerLevel level, BlockPos pos) {
        int n = 0;
        if (level.getBlockEntity(pos) instanceof Container c)
            for (int i = 0; i < c.getContainerSize(); i++) n += MountainHeart.count(c.getItem(i));
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(pos))) {
            if (e instanceof net.minecraft.world.entity.decoration.ItemFrame f) n += MountainHeart.count(f.getItem());
            else if (e instanceof Container c && !(e instanceof net.minecraft.world.entity.player.Player))
                for (int i = 0; i < c.getContainerSize(); i++) n += MountainHeart.count(c.getItem(i));
        }
        return n;
    }

    private static int crackId(BlockPos pos) {
        return 0x7D000000 | (int) (pos.asLong() & 0x00FFFFFF) ^ (int) (pos.asLong() >>> 40);
    }

    /** Нагнетание: f — 0…1. */
    private static void simmer(ServerLevel level, BlockPos pos, long k, float f, long t) {
        // Трещины расползаются: радиус растёт с 1 до 5 блоков, стадия — с 0 до 9.
        Set<BlockPos> cracks = CRACKS.computeIfAbsent(k, x -> new HashSet<>());
        int r = 1 + (int) (f * 4);
        for (int i = 0; i < 6 && cracks.size() < MAX_CRACKS; i++) {
            BlockPos b = pos.offset(level.random.nextInt(2 * r + 1) - r, level.random.nextInt(2 * r + 1) - r, level.random.nextInt(2 * r + 1) - r);
            if (b.equals(pos) || level.getBlockState(b).isAir() || !level.getBlockState(b).isSolidRender(level, b)) continue;
            boolean open = false;
            for (var d : net.minecraft.core.Direction.values()) if (level.getBlockState(b.relative(d)).isAir()) { open = true; break; }
            if (open) cracks.add(b.immutable());
        }
        int stage = Math.min(9, (int) (f * 10));
        if (t % 40 == 7 || level.random.nextInt(4) == 0)
            for (BlockPos b : cracks) level.destroyBlockProgress(crackId(b), b, stage);

        // Угли из трещин, пепел в воздухе.
        int embers = 1 + (int) (f * 5);
        for (BlockPos b : cracks) {
            if (embers-- <= 0) break;
            if (level.random.nextInt(3) != 0) continue;
            level.sendParticles(ParticleTypes.SMALL_FLAME, b.getX() + level.random.nextDouble(), b.getY() + 1.05, b.getZ() + level.random.nextDouble(), 1, 0, 0, 0, 0);
        }
        double spread = 2 + f * 5;
        for (int i = 0; i < 3 + (int) (f * 9); i++)
            level.sendParticles(i % 2 == 0 ? ParticleTypes.WHITE_ASH : ParticleTypes.ASH,
                    pos.getX() + 0.5 + (level.random.nextDouble() * 2 - 1) * spread, pos.getY() + 0.5 + level.random.nextDouble() * 3,
                    pos.getZ() + 0.5 + (level.random.nextDouble() * 2 - 1) * spread, 4, 0.8, 0.8, 0.8, 0.01);
        if (f > 0.6F) level.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 1, 0.3, 0.1, 0.3, 0);

        // Сердца раскаляются; стук всё чаще: от раза в 3 с до каждых 0,5 с, громче и выше.
        setLook(level, pos, AWAKE);
        int period = Math.max(1, Math.round(6 * (1 - f)));
        if ((t / 10) % period == 0)
            level.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 0.8F + f * 1.2F, 0.5F + f * 0.4F);
        if (f > 0.8F && level.random.nextInt(3) == 0)
            level.playSound(null, pos, SoundEvents.BASALT_BREAK, SoundSource.BLOCKS, 0.6F, 0.5F);
    }

    private static void setLook(ServerLevel level, BlockPos pos, CustomModelData look) {
        boolean hot = look.equals(AWAKE);
        if (level.getBlockEntity(pos) instanceof Container c) {
            boolean changed = false;
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack s = c.getItem(i);
                if (MountainHeart.is(s) && !look.equals(s.get(DataComponents.CUSTOM_MODEL_DATA))) {
                    s.set(DataComponents.CUSTOM_MODEL_DATA, look);
                    MountainHeart.setLore(s, hot);
                    changed = true;
                }
            }
            if (changed) c.setChanged();
        }
        for (Container c : entityContainers(level, pos)) {
            boolean changed = false;
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack s = c.getItem(i);
                if (MountainHeart.is(s) && !look.equals(s.get(DataComponents.CUSTOM_MODEL_DATA))) {
                    s.set(DataComponents.CUSTOM_MODEL_DATA, look);
                    MountainHeart.setLore(s, hot);
                    changed = true;
                }
            }
            if (changed) c.setChanged();
        }
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, new net.minecraft.world.phys.AABB(pos))) {
            ItemStack s = e.getItem();
            if (!MountainHeart.is(s) || look.equals(s.get(DataComponents.CUSTOM_MODEL_DATA))) continue;
            ItemStack c = s.copy();
            c.set(DataComponents.CUSTOM_MODEL_DATA, look);
            MountainHeart.setLore(c, hot);
            e.setItem(c, false);
        }
    }

    /** Сущности-хранилища (вагонетка с сундуком, лодка с сундуком…) в этой точке. */
    private static List<Container> entityContainers(ServerLevel level, BlockPos pos) {
        List<Container> out = new ArrayList<>();
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(pos).inflate(0.5),
                e -> e instanceof Container && !(e instanceof net.minecraft.world.entity.player.Player)))
            out.add((Container) e);
        return out;
    }

    private static void calmDown(ServerLevel level, long k) {
        HEAT.remove(k);
        Set<BlockPos> cracks = CRACKS.remove(k);
        if (cracks != null) for (BlockPos b : cracks) level.destroyBlockProgress(crackId(b), b, -1);
        setLook(level, BlockPos.of(k), ASLEEP);
    }

    private static void detonate(ServerLevel level, long k, long t) {
        BlockPos pos = BlockPos.of(k);
        calmDown(level, k);
        // Сердца — из хранилища наружу до взрыва; после — разлетаются (взрыв их не берёт, см. HeartBlastProofMixin).
        List<ItemStack> hearts = new ArrayList<>();
        List<Container> holders = new ArrayList<>(entityContainers(level, pos));
        if (level.getBlockEntity(pos) instanceof Container c) holders.add(c);
        for (Container c : holders) {
            for (int i = 0; i < c.getContainerSize(); i++)
                if (MountainHeart.is(c.getItem(i))) {
                    ItemStack h = c.getItem(i).copy();
                    h.set(DataComponents.CUSTOM_MODEL_DATA, ASLEEP);
                    MountainHeart.setLore(h, false);
                    hearts.add(h);
                    c.setItem(i, ItemStack.EMPTY);
                }
            c.setChanged();
        }
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, POWER, Level.ExplosionInteraction.MOB);
        for (ItemStack h : hearts) {
            ItemEntity it = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, h,
                    (level.random.nextDouble() - 0.5) * 0.6, 0.35 + level.random.nextDouble() * 0.2, (level.random.nextDouble() - 0.5) * 0.6);
            it.setDefaultPickUpDelay();
            level.addFreshEntity(it);
        }
        HeartStashes.stashes(level).remove(k);
        CALM.put(k, t + COOLDOWN_TICKS);
        Dev.log(level.getServer(), "[tldb] детонация склада Сердец у {}: выброшено Сердец {}", pos.toShortString(), hearts.size());
    }
}
