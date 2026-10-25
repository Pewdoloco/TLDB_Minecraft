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
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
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

    /** Новый звук в Attract to Sound (все пути, включая голосовой чат, сходятся в SoundTracker.addSound). */
    public static void onSound(String dimension, BlockPos pos, double range) {
        if (pos == null || dimension == null || range <= 0) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        if (!server.isSameThread()) {
            server.execute(() -> onSound(dimension, pos, range));
            return;
        }
        List<Map.Entry<Mob, Vigil>> entries;
        synchronized (VIGIL) { entries = new ArrayList<>(VIGIL.entrySet()); }
        if (entries.isEmpty()) return;
        Vec3 at = Vec3.atCenterOf(pos);
        double r = Math.min(range, VIGIL_RANGE);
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
            if (mob.distanceToSqr(at) > r * r || mob.distanceToSqr(p) > VIGIL_RANGE * VIGIL_RANGE) continue;
            force(mob, p, "услышал тебя");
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
