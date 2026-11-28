package pewdoloco.tldb;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import pewdoloco.tldb.mixin.CombatGoalAccess;
import pewdoloco.tldb.mixin.CombatPlayerAccess;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Opt-in, bounded, read-only diagnostics. It never sets targets, health, goals, or damage values. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class CombatAudit {
    public static final String PROBE = "tldb.combat_probe";
    private static final Map<UUID, Integer> WATCHERS = new HashMap<>();
    private static final Map<UUID, String> STATES = new HashMap<>();
    private static final Map<UUID, Integer> TARGET_LOG_AT = new HashMap<>();
    private static final Map<UUID, Attempt> PROBES = new HashMap<>();
    private static final ThreadLocal<ArrayDeque<Attempt>> STACK = ThreadLocal.withInitial(ArrayDeque::new);
    private static long serial;

    private CombatAudit() {}

    public static boolean watched(LivingEntity entity) {
        return entity instanceof ServerPlayer player
                && (WATCHERS.containsKey(player.getUUID()) || player.getTags().contains(PROBE))
                && Dev.on(player.server);
    }

    public static final class Attempt {
        final long id = ++serial;
        final LivingEntity entity;
        final DamageSource source;
        final float amount, beforeHealth, beforeAbsorption;
        final int beforeMain, beforeOff, iframe, spawnGrace;
        final boolean blocking;
        final net.minecraft.world.phys.Vec3 position, sourcePosition;
        final float yaw;
        public boolean result;
        public boolean incoming, cancelled, shield;
        public float blocked, shieldDamage, finalDamage = Float.NaN;
        public float healthLost, absorptionLost;
        public int mainWear, offWear;
        Attempt(LivingEntity entity, DamageSource source, float amount) {
            this.entity = entity; this.source = source; this.amount = amount;
            beforeHealth = entity.getHealth(); beforeAbsorption = entity.getAbsorptionAmount();
            beforeMain = entity.getMainHandItem().getDamageValue(); beforeOff = entity.getOffhandItem().getDamageValue();
            iframe = entity.invulnerableTime; blocking = entity.isBlocking();
            spawnGrace = ((CombatPlayerAccess) entity).tldb$spawnProtection();
            position = entity.position(); sourcePosition = source.getSourcePosition(); yaw = entity.getYRot();
        }
    }

    public static Attempt begin(LivingEntity entity, DamageSource source, float amount) {
        var attempt = new Attempt(entity, source, amount);
        STACK.get().push(attempt);
        return attempt;
    }

    public static void finish(Attempt a, boolean returned) {
        try {
            a.healthLost = a.beforeHealth - a.entity.getHealth();
            a.absorptionLost = a.beforeAbsorption - a.entity.getAbsorptionAmount();
            a.mainWear = a.entity.getMainHandItem().isEmpty() ? -1 : a.entity.getMainHandItem().getDamageValue() - a.beforeMain;
            a.offWear = a.entity.getOffhandItem().isEmpty() ? -1 : a.entity.getOffhandItem().getDamageValue() - a.beforeOff;
            if (a.entity.getTags().contains(PROBE)) PROBES.put(a.entity.getUUID(), a);
            var player = (ServerPlayer) a.entity;
            Dev.log(player.server, "[TLDB COMBAT] {}", String.format(Locale.ROOT,
                    "id=%d victim=%d source=%s attacker=%s amount=%.2f returned=%s result=%s HP=%.2f->%.2f absorption=%.2f->%.2f iframeBefore=%d spawnGrace=%d blockingBefore=%s incoming=%s cancelled=%s shield=%s blocked=%.2f shieldDamage=%.2f finalDamage=%.2f handWear=%d/%d position=%s sourcePosition=%s yaw=%.1f",
                    a.id, a.entity.getId(), a.source.getMsgId(), who(a.source.getEntity()), a.amount, returned, a.result,
                    a.beforeHealth, a.entity.getHealth(), a.beforeAbsorption, a.entity.getAbsorptionAmount(),
                    a.iframe, a.spawnGrace, a.blocking, a.incoming, a.cancelled, a.shield, a.blocked, a.shieldDamage, a.finalDamage, a.mainWear, a.offWear,
                    a.position, a.sourcePosition, a.yaw));
        } finally {
            STACK.get().pop();
            if (STACK.get().isEmpty()) STACK.remove();
        }
    }

    static Attempt takeProbe(ServerPlayer player) { return PROBES.remove(player.getUUID()); }

    private static Attempt current(LivingEntity entity) {
        if (!watched(entity)) return null;
        return STACK.get().peek();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void incoming(LivingIncomingDamageEvent event) {
        var a = current(event.getEntity());
        if (a == null || a.entity != event.getEntity()) return;
        a.incoming = true; a.cancelled = event.isCanceled();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void shield(LivingShieldBlockEvent event) {
        var a = current(event.getEntity());
        if (a == null || a.entity != event.getEntity()) return;
        a.shield = event.getBlocked();
        a.blocked = a.shield ? event.getBlockedDamage() : 0;
        a.shieldDamage = a.shield ? event.shieldDamage() : 0;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforeDamage(LivingDamageEvent.Pre event) {
        var a = current(event.getEntity());
        if (a != null && a.entity == event.getEntity()) a.finalDamage = event.getNewDamage();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterDamage(LivingDamageEvent.Post event) {
        var a = current(event.getEntity());
        if (a == null || a.entity != event.getEntity()) return;
        a.finalDamage = event.getNewDamage(); a.blocked = event.getBlockedDamage(); a.shieldDamage = event.getShieldDamage();
    }

    public static int watch(CommandSourceStack source, boolean enabled) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player = source.getPlayerOrException();
        if (!Dev.on(player.server)) return 0;
        if (enabled) WATCHERS.put(player.getUUID(), player.server.getTickCount() + 2400);
        else WATCHERS.remove(player.getUUID());
        if (WATCHERS.isEmpty()) { STATES.clear(); TARGET_LOG_AT.clear(); }
        player.sendSystemMessage(Component.literal(enabled
                ? "[Проверка ИИ] Наблюдение включено на 2 минуты. Цели и урон не меняются; результаты в журнале сервера. Стоп: /function tldb_testkit:v11/ai_watch_off"
                : "[Проверка ИИ] Наблюдение выключено."));
        return 1;
    }

    private static String who(net.minecraft.world.entity.Entity entity) {
        return entity == null ? "none" : entity.getId() + ":" + entity.getType().getDescriptionId();
    }

    private static String running(GoalSelector selector) {
        var result = new ArrayList<String>();
        for (var goal : selector.getAvailableGoals()) if (goal.isRunning())
            result.add(goal.getPriority() + ":" + goal.getGoal().getClass().getSimpleName() + goal.getFlags());
        return result.toString();
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (WATCHERS.isEmpty() || event.getServer().getTickCount() % 20 != 0) return;
        var server = event.getServer();
        if (!Dev.on(server)) { WATCHERS.clear(); STATES.clear(); TARGET_LOG_AT.clear(); return; }
        for (var id : new ArrayList<>(WATCHERS.keySet())) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null || server.getTickCount() >= WATCHERS.get(id)) {
                WATCHERS.remove(id);
                if (player != null) player.sendSystemMessage(Component.literal("[Проверка ИИ] Две минуты истекли, наблюдение выключено."));
                continue;
            }
            var mobs = player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24));
            mobs.sort(Comparator.comparingDouble(player::distanceToSqr));
            for (Mob mob : mobs.subList(0, Math.min(8, mobs.size()))) {
                if (STATES.size() >= 128 && !STATES.containsKey(mob.getUUID())) continue;
                var access = (CombatGoalAccess) mob;
                String state = "target=" + who(mob.getTarget()) + " vehicle=" + who(mob.getVehicle())
                        + " controller=" + who(mob.getControllingPassenger()) + " lastAttacker=" + who(mob.getLastHurtByMob())
                        + " noAI=" + mob.isNoAi() + " feared=" + GuardHorn.isFeared(mob)
                        + " goals=" + running(access.tldb$combatGoals()) + " targets=" + running(access.tldb$combatTargets());
                if (mob instanceof net.minecraft.world.entity.monster.AbstractSkeleton)
                    state += " eaiAvoid=" + insane96mcp.enhancedai.module.skeleton.SkeletonFleeTarget.AVOID_TARGET.get(mob)
                            + " eaiShootWhileAvoiding=" + insane96mcp.enhancedai.module.skeleton.SkeletonFleeTarget.ATTACK_WHEN_AVOIDING.get(mob);
                if (!state.equals(STATES.put(mob.getUUID(), state)))
                    Dev.log(server, "[TLDB AI] player={} mob={} pos={} playerLight={}/{} HP={}/{} {}", player.getUUID(), who(mob),
                            mob.blockPosition().toShortString(), player.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, player.blockPosition()),
                            player.level().getBrightness(net.minecraft.world.level.LightLayer.SKY, player.blockPosition()), mob.getHealth(), mob.getMaxHealth(), state);
            }
        }
        if (WATCHERS.isEmpty()) { STATES.clear(); TARGET_LOG_AT.clear(); }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void targetChange(LivingChangeTargetEvent event) {
        if (WATCHERS.isEmpty() || !(event.getEntity() instanceof Mob mob)) return;
        if (!STATES.containsKey(mob.getUUID())) return;
        for (var player : mob.level().players()) {
            if (!(player instanceof ServerPlayer p) || !WATCHERS.containsKey(p.getUUID()) || p.distanceToSqr(mob) > 576 || !Dev.on(p.server)) continue;
            int now = p.server.getTickCount();
            if (now - TARGET_LOG_AT.getOrDefault(mob.getUUID(), now - 20) < 20) return;
            TARGET_LOG_AT.put(mob.getUUID(), now);
            Dev.log(p.server, "[TLDB AI TARGET] mob={} previous={} candidate={} cancelled={}", who(mob), who(mob.getTarget()),
                    who(event.getNewAboutToBeSetTarget()), event.isCanceled());
            break;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void explosionStart(ExplosionEvent.Start event) {
        explosion(event, "start", event.isCanceled());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void explosionDetonate(ExplosionEvent.Detonate event) {
        explosion(event, "detonate", false);
    }

    private static void explosion(ExplosionEvent event, String stage, boolean cancelled) {
        if (WATCHERS.isEmpty() || event.getLevel().isClientSide) return;
        var blast = event.getExplosion();
        for (var candidate : event.getLevel().players()) {
            if (!(candidate instanceof ServerPlayer p) || !WATCHERS.containsKey(p.getUUID()) || !Dev.on(p.server)) continue;
            double distance = p.position().distanceTo(blast.center());
            if (distance > Math.max(24, blast.radius() * 2 + 1)) continue;
            boolean listed = event instanceof ExplosionEvent.Detonate detonate && detonate.getAffectedEntities().contains(p);
            Dev.log(p.server, "[TLDB EXPLOSION] player={} stage={} source={} radius={} distance={} exposure={} listed={} cancelled={}",
                    p.getUUID(), stage, who(blast.getDirectSourceEntity()), blast.radius(), distance,
                    net.minecraft.world.level.Explosion.getSeenPercent(blast.center(), p), listed, cancelled);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        WATCHERS.remove(event.getEntity().getUUID());
        if (WATCHERS.isEmpty()) { STATES.clear(); TARGET_LOG_AT.clear(); }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        WATCHERS.clear(); STATES.clear(); TARGET_LOG_AT.clear(); PROBES.clear(); STACK.remove();
    }
}
