package pewdoloco.tldb;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Чутьё шахтёров Enhanced AI (кроме Cave Dweller — у него своя логика).
 * <ul>
 *   <li><b>Бдительность.</b> Потерял цель-игрока — ещё 30 с (и пока игрок в 48 блоках) «настороже».
 *       Сам по себе за игроком не идёт и ничего не ломает, но любой звук этого игрока (шаги, блоки, голосовой чат)
 *       сразу возвращает цель — и шахтёр роет к нему напрямик.</li>
 *   <li><b>Вплотную.</b> Без цели, а игрок в 3,5 блока за стеной (не видно) — чует его и роет к нему.</li>
 * </ul>
 * Цель выставляем в обход отмены Attract to Sound «не видно сквозь стены» (см. {@link #isForcing()}).
 */
public final class MinerSenses {
    public static final int VIGIL_TICKS = 30 * 20;
    private static final double VIGIL_RANGE = 48;
    private static final double OWN_SOUND_RANGE = 6;
    private static final double NEAR_RANGE = 3.5;
    private static final double NEAR_DY = 2.5;
    public static final String DEBUG_TAG = "tldb.dbg_miners";

    private static final Map<Mob, Vigil> VIGIL = new WeakHashMap<>();
    private static boolean forcing;

    private record Vigil(UUID player, long seenAt) {}

    private MinerSenses() {}

    /** Сейчас мы сами выставляем цель шахтёру — Attract to Sound не должен её отменять. */
    public static boolean isForcing() {
        return forcing;
    }

    private static boolean usable(Player p) {
        // Лежащего без сознания (Hardcore Revival) не слышим и не чуем: мод сам снимает с него цели мобов.
        return p.isAlive() && !p.isCreative() && !p.isSpectator()
                && !net.blay09.mods.hardcorerevival.api.HardcoreRevivalAPI.isKnockedOut(p);
    }

    /** Каждый тик из цели «копать к цели»: запомнить, кого преследует; без цели — проверить, нет ли игрока вплотную за стеной. */
    public static void observe(Mob mob) {
        if (mob.level().isClientSide) return;
        LivingEntity t = mob.getTarget();
        long now = mob.level().getGameTime();
        if (t instanceof Player p) {
            if (usable(p)) synchronized (VIGIL) { VIGIL.put(mob, new Vigil(p.getUUID(), now)); }
            return;
        }
        if (t != null || (mob.tickCount + mob.getId()) % 10 != 0) return;
        Player best = null;
        double bestD = NEAR_RANGE * NEAR_RANGE;
        for (Player p : mob.level().players()) {
            if (!usable(p) || Math.abs(p.getY() - mob.getY()) > NEAR_DY) continue;
            double d = p.distanceToSqr(mob);
            if (d <= bestD) { bestD = d; best = p; }
        }
        if (best != null && !mob.hasLineOfSight(best)) force(mob, best, "чует тебя за стеной");
    }

    /** Сколько секунд бдительности осталось (цели нет), иначе -1. */
    public static int vigilLeft(Mob mob) {
        if (mob.getTarget() != null) return -1;
        Vigil v;
        synchronized (VIGIL) { v = VIGIL.get(mob); }
        if (v == null) return -1;
        long left = VIGIL_TICKS - (mob.level().getGameTime() - v.seenAt());
        if (left <= 0) return -1;
        Player p = mob.level().getPlayerByUUID(v.player());
        if (p == null || mob.distanceToSqr(p) > VIGIL_RANGE * VIGIL_RANGE) return -1;
        return (int) Math.ceil(left / 20.0);
    }

    /** Новый звук в Attract to Sound (все пути, включая голосовой чат, сходятся в SoundTracker.addSound). */
    public static void onSound(String dimension, BlockPos pos, double range, double weight, String soundId) {
        if (pos == null || dimension == null || range <= 0) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        if (!server.isSameThread()) {
            server.execute(() -> onSound(dimension, pos, range, weight, soundId));
            return;
        }
        List<Map.Entry<Mob, Vigil>> entries;
        synchronized (VIGIL) { entries = new ArrayList<>(VIGIL.entrySet()); }
        if (entries.isEmpty()) return;
        Vec3 at = Vec3.atCenterOf(pos);
        for (Map.Entry<Mob, Vigil> e : entries) {
            Mob mob = e.getKey();
            Vigil v = e.getValue();
            if (mob == null || !mob.isAlive() || mob.isRemoved()
                    || mob.level().getGameTime() - v.seenAt() > VIGIL_TICKS) {
                synchronized (VIGIL) { VIGIL.remove(mob); }
                continue;
            }
            if (mob.getTarget() != null || !mob.level().dimension().location().toString().equals(dimension)) continue;
            Player p = mob.level().getPlayerByUUID(v.player());
            if (p == null || !usable(p)) continue;
            if (p.position().distanceToSqr(at) > OWN_SOUND_RANGE * OWN_SOUND_RANGE) continue; // шумит не этот игрок
            if (mob.distanceToSqr(p) > VIGIL_RANGE * VIGIL_RANGE) continue;
            double r = Math.min(muffled(mob, pos, range, weight, soundId), VIGIL_RANGE); // стены глушат, как у самого Attract to Sound
            if (mob.distanceToSqr(at) > r * r) continue;
            force(mob, p, "услышал тебя");
        }
    }

    private static double muffled(Mob mob, BlockPos pos, double range, double weight, String soundId) {
        try {
            double[] m = com.example.soundattract.tracking.SoundTracker.applyBlockMuffling(
                    mob.level(), pos, mob.blockPosition(), range, weight, soundId, false);
            return m != null && m.length > 0 ? m[0] : range;
        } catch (RuntimeException e) {
            return range;
        }
    }

    private static final class Progress {
        Vec3 pos;
        long since;
        long cooldownUntil;
    }

    private static final Map<Mob, Progress> PROGRESS = new WeakHashMap<>();

    /**
     * Сквозь толпу: шахтёр с целью 1 с не продвигается, а прямо перед ним (в сторону цели) стоит враждебный моб
     * не-шахтёр такого же размера — меняются местами. Только если обоим хватает места; не чаще раза в 1,5 с.
     */
    public static void crowdPush(Mob mob) {
        LivingEntity t = mob.getTarget();
        if (t == null || mob.level().isClientSide || (mob.tickCount + mob.getId()) % 5 != 0) return;
        long now = mob.level().getGameTime();
        Progress pr;
        synchronized (PROGRESS) { pr = PROGRESS.computeIfAbsent(mob, k -> new Progress()); }
        Vec3 pos = mob.position();
        if (pr.pos == null || pr.pos.distanceToSqr(pos) > 0.25) { pr.pos = pos; pr.since = now; return; }
        if (now - pr.since < 20 || now < pr.cooldownUntil || mob.distanceToSqr(t) < 2.5 * 2.5) return;
        Vec3 to = new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ());
        if (to.lengthSqr() < 1e-4) return;
        to = to.normalize();
        Mob best = null;
        double bestD = Double.MAX_VALUE;
        for (Mob o : mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(1.5, 0.5, 1.5), o -> o != mob && o.isAlive())) {
            if (!(o instanceof net.minecraft.world.entity.monster.Enemy) || o instanceof pt.gif.cave_dweller.entity.CaveDwellerEntity
                    || (o instanceof MinerFlag f && f.tldb$isMiner()) || o.isPassenger() || o.isVehicle()) continue;
            if (Math.abs(o.getBbWidth() - mob.getBbWidth()) > 0.15 || Math.abs(o.getBbHeight() - mob.getBbHeight()) > 0.15) continue;
            if (Math.abs(o.getY() - mob.getY()) > 0.6) continue;
            Vec3 d = new Vec3(o.getX() - mob.getX(), 0, o.getZ() - mob.getZ());
            double len = d.length();
            if (len < 0.2 || len > 1.6 || d.scale(1 / len).dot(to) < 0.7) continue;
            if (o.distanceToSqr(t) >= mob.distanceToSqr(t)) continue;
            if (len < bestD) { bestD = len; best = o; }
        }
        if (best == null) return;
        Vec3 a = mob.position(), b = best.position();
        if (!mob.level().noCollision(mob, mob.getBoundingBox().move(b.subtract(a)))
                || !mob.level().noCollision(best, best.getBoundingBox().move(a.subtract(b)))) return;
        mob.teleportTo(b.x, b.y, b.z);
        best.teleportTo(a.x, a.y, a.z);
        mob.getNavigation().stop();
        best.getNavigation().stop();
        pr.cooldownUntil = now + 30;
        pr.pos = null;
        if (mob.getTags().contains("tldb.dig_log"))
            com.mojang.logging.LogUtils.getLogger().info("[tldb dig {} t={}] swap with {} -> {}", mob.getId(), now,
                    best.getType().getDescriptionId(), BlockPos.containing(b).toShortString());
        for (Player p : mob.level().players()) {
            if (p.getTags().contains(DEBUG_TAG) && p.distanceToSqr(mob) <= 32 * 32)
                p.sendSystemMessage(Component.literal("[шахтёр " + mob.getId() + "] протиснулся вперёд мимо ")
                        .append(best.getType().getDescription()).withStyle(ChatFormatting.GRAY));
        }
    }

    /** Выставить цель в обход отмены Attract to Sound (для отладки и проверок). */
    public static void forceTarget(Mob mob, LivingEntity target) {
        forcing = true;
        try {
            mob.setTarget(target);
        } finally {
            forcing = false;
        }
    }

    private static void force(Mob mob, Player p, String why) {
        forcing = true;
        try {
            mob.setTarget(p);
        } finally {
            forcing = false;
        }
        if (mob.getTarget() == p && p.getTags().contains(DEBUG_TAG)) {
            p.sendSystemMessage(Component.literal("[шахтёр] " + why + " — копает к тебе ("
                    + String.format("%.1f", mob.distanceTo(p)) + " бл.)").withStyle(ChatFormatting.GRAY));
        }
    }
}
