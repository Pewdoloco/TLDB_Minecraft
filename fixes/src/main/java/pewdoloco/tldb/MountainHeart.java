package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * «Сердце горы» (сердце моря с custom_data tldb_heart, не уникальное). Лежит в замурованных тайниках под горными
 * пиками (структура tldb:mountain_heart, scripts/gen_mountain_heart.py).
 * <ul>
 *   <li>Спит, пока у хозяина больше одного сердца (tldb.hp &gt; 2). На последнем сердце просыпается: раскалённый
 *       вид (custom_model_data 4) и сердцебиение, слышное только хозяину.</li>
 *   <li>Окончательная смерть (последнее сердце, Hardcore Revival не перехватил — истёк таймер, добили, лава) —
 *       отменяется: Сердце рассыпается, игрок встаёт с 3 сердцами (это новый максимум), враждебные мобы в 12 блоках
 *       гибнут, Cave Dweller исчезает; боссы и Хранитель не затронуты. Не спасает от пустоты и /kill.</li>
 *   <li>В инвентаре — не больше одного: второе не поднять (глухой каменный звук), лишнее из сундука выпадает.</li>
 *   <li>Тайник с Сердцем гудит сквозь камень в ~24 блоках — пока Сердце не взято.</li>
 * </ul>
 */
public final class MountainHeart {
    private static final double BLAST = 12;
    /** Гул тайника слышен в 24 блоках (звук громкостью 1.8 — до ~29 блоков). */
    private static final int HUM_RANGE = 24;
    private static final int RISE_HP = 6;
    private static final ResourceKey<Structure> CACHE = ResourceKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("tldb", "mountain_heart"));
    private static final CustomModelData ASLEEP = new CustomModelData(3), AWAKE = new CustomModelData(4);
    private static final Map<UUID, Long> REFUSED = new ConcurrentHashMap<>();

    private MountainHeart() {}

    public static boolean is(ItemStack s) {
        if (s.isEmpty()) return false;
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d != null && d.copyTag().getBoolean("tldb_heart");
    }

    public static boolean has(Player p) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (is(inv.getItem(i))) return true;
        return false;
    }

    /** Максимум здоровья по «расколотым сердцам» (половинки), -1 — нет счёта. */
    private static int hp(ServerPlayer p) {
        Scoreboard sb = p.server.getScoreboard();
        Objective obj = sb.getObjective("tldb.hp");
        if (obj == null) return -1;
        ReadOnlyScoreInfo s = sb.getPlayerScoreInfo(p, obj);
        return s == null ? -1 : s.value();
    }

    private static boolean lastHeart(ServerPlayer p) {
        int hp = hp(p);
        return hp > 0 && hp <= 2;
    }

    /** Из ServerLevel.tick: вид, сердцебиение, «не больше одного», гул тайников. */
    public static void tick(ServerLevel level) {
        long t = level.getGameTime();
        if (t % 10 != 5) return;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            Inventory inv = p.getInventory();
            boolean awake = lastHeart(p), found = false;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (!is(s)) continue;
                if (found || s.getCount() > 1) {
                    ItemStack extra = found ? inv.removeItemNoUpdate(i) : s.split(s.getCount() - 1);
                    p.drop(extra, false, false);
                    refuse(level, p);
                    if (found) continue;
                }
                found = true;
                CustomModelData want = awake ? AWAKE : ASLEEP;
                if (!want.equals(s.get(DataComponents.CUSTOM_MODEL_DATA))) s.set(DataComponents.CUSTOM_MODEL_DATA, want);
            }
            if (found && awake && t % 30 == 5)
                p.connection.send(new ClientboundSoundPacket(h(SoundEvents.WARDEN_HEARTBEAT), SoundSource.PLAYERS,
                        p.getX(), p.getY(), p.getZ(), 0.7F, 0.8F, level.random.nextLong()));
            if (t % 40 == 5 && level.dimension() == Level.OVERWORLD) hum(level, p);
        }
    }

    /** Второе Сердце не берётся: глухой каменный звук (не чаще раза в 2 с). */
    public static void refuse(ServerLevel level, Player p) {
        long now = level.getGameTime();
        Long last = REFUSED.get(p.getUUID());
        if (last != null && now - last < 40) return;
        REFUSED.put(p.getUUID(), now);
        level.playSound(null, p.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.PLAYERS, 0.8F, 0.5F);
    }

    private static void hum(ServerLevel level, ServerPlayer p) {
        Structure cache = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(CACHE);
        if (cache == null) return;
        int cx = p.getBlockX() >> 4, cz = p.getBlockZ() >> 4;
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) {
                LevelChunk c = level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (c == null) continue;
                StructureStart start = c.getStartForStructure(cache);
                if (start == null || !start.isValid()) continue;
                BoundingBox box = start.getBoundingBox();
                BlockPos mid = box.getCenter();
                if (mid.distSqr(p.blockPosition()) > HUM_RANGE * HUM_RANGE) continue;
                BlockPos barrel = findFullBarrel(level, box);
                if (barrel == null) continue;
                p.connection.send(new ClientboundSoundPacket(h(SoundEvents.BEACON_AMBIENT), SoundSource.BLOCKS,
                        barrel.getX() + 0.5, barrel.getY() + 0.5, barrel.getZ() + 0.5, 1.8F, 0.5F, level.random.nextLong()));
            }
    }

    /** Бочка тайника, в которой Сердце ещё лежит (или лут ещё не разложен). */
    private static BlockPos findFullBarrel(ServerLevel level, BoundingBox box) {
        for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (!level.getBlockState(pos).is(Blocks.BARREL)) continue;
            if (!(level.getBlockEntity(pos) instanceof BarrelBlockEntity b)) continue;
            if (b.getLootTable() != null) return pos.immutable();
            for (int i = 0; i < b.getContainerSize(); i++) if (is(b.getItem(i))) return pos.immutable();
        }
        return null;
    }

    /** Из CommonHooks.onLivingDeath (смерть не отменена никем): true — Сердце спасло. */
    public static boolean trySave(ServerPlayer p, DamageSource src) {
        // Не спасает от пустоты и /kill. Таймер Hardcore Revival тоже «пробивает неуязвимость», поэтому не по тегу.
        if (src.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD) || src.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL) || !lastHeart(p)) return false;
        Inventory inv = p.getInventory();
        int slot = -1;
        for (int i = 0; i < inv.getContainerSize(); i++) if (is(inv.getItem(i))) { slot = i; break; }
        if (slot < 0) return false;
        inv.getItem(slot).shrink(1);
        ServerLevel level = p.serverLevel();

        try {
            if (net.blay09.mods.hardcorerevival.HardcoreRevivalManager.isKnockedOut(p))
                net.blay09.mods.hardcorerevival.HardcoreRevivalManager.wakeup(p, false);
        } catch (RuntimeException | LinkageError ignored) {
        }
        Scoreboard sb = p.server.getScoreboard();
        Objective hpObj = sb.getObjective("tldb.hp"), heartsObj = sb.getObjective("tldb.hearts");
        if (hpObj != null) sb.getOrCreatePlayerScore(p, hpObj).set(RISE_HP);
        if (heartsObj != null) sb.getOrCreatePlayerScore(p, heartsObj).set(RISE_HP / 2);
        var maxHp = p.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) maxHp.setBaseValue(RISE_HP);
        p.setHealth(RISE_HP);
        p.clearFire();
        p.invulnerableTime = 60;
        p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 15 * 20, 0));

        int killed = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(BLAST), m -> m.isAlive() && m instanceof Enemy)) {
            if (m instanceof Warden || m.getType().is(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES)) continue;
            if (m instanceof CaveDwellerEntity d) d.disappear();
            else m.kill();
            killed++;
        }
        level.playSound(null, p.blockPosition(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 1.5F, 0.6F);
        level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.2F, 0.5F);
        level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 2.0F, 0.5F);
        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState());
        level.sendParticles(dust, p.getX(), p.getY() + 1, p.getZ(), 250, BLAST / 3, 1.0, BLAST / 3, 0.2);
        level.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 1, p.getZ(), 12, BLAST / 3, 0.5, BLAST / 3, 0);
        level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 60, 0.6, 1.0, 0.6, 0.05);
        com.mojang.logging.LogUtils.getLogger().info("[tldb] сердце горы спасло {} ({}), погибло мобов: {}",
                p.getGameProfile().getName(), src.getMsgId(), killed);
        return true;
    }

    /** Для звуков, которые в 1.21.1 — Holder. */
    private static Holder<SoundEvent> h(SoundEvent e) {
        return Holder.direct(e);
    }
}
