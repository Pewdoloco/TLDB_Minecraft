package pewdoloco.tldb;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * «Рог стража» (уникальная находка, рог козы, custom_data tldb_unique:"guard_horn") — кнопка паники с ценой.
 * <ul>
 *   <li>Враждебные мобы в 16 блоках в страхе: цель им выставить нельзя, их цели движения и атаки отключены,
 *       они бегут прочь; криперы гасят запал. Cave Dweller не боится.</li>
 *   <li>Звук рога уходит в Attract to Sound на 100 блоков — когда страх пройдёт, все идут туда.</li>
 *   <li>Тьма привыкает к рогу: за последние 10 минут 1-й раз — страх 7 с, 2-й — 4 с, 3-й и дальше — страха нет,
 *       мобы в 32 блоках впадают в ярость (бросаются на трубача, быстрее и сильнее 30 с).</li>
 *   <li>Перезарядка 60 с (на все рога козы игрока — так устроены кулдауны).</li>
 * </ul>
 */
public final class GuardHorn {
    public static final String ID = "guard_horn";
    private static final double FEAR_RANGE = 16, RAGE_RANGE = 32, CALL_RANGE = 100;
    private static final int COOLDOWN = 60 * 20;
    private static final long MEMORY = 10 * 60 * 20;
    private static final Map<Mob, Long> FEAR = new WeakHashMap<>();
    private static final Map<UUID, Deque<Long>> BLOWS = new ConcurrentHashMap<>();

    /** Состояние моба в этом тике. */
    public enum State { NONE, FEARED, ENDED }

    private GuardHorn() {}

    public static boolean is(ItemStack s) {
        return ID.equals(UniqueLoot.idOf(s));
    }

    public static boolean isFeared(Mob m) {
        if (FEAR.isEmpty()) return false;
        Long until;
        synchronized (FEAR) { until = FEAR.get(m); }
        return until != null && m.level().getGameTime() <= until;
    }

    /** После того как рог прозвучал (InstrumentItem.use). */
    public static void blown(ServerLevel level, Player player, ItemStack horn) {
        long now = level.getGameTime();
        Deque<Long> q = BLOWS.computeIfAbsent(player.getUUID(), k -> new ArrayDeque<>());
        int n;
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() > MEMORY) q.pollFirst();
            q.addLast(now);
            n = q.size();
        }
        updateLook(player, horn, now);

        int scared = 0, enraged = 0;
        if (n <= 2) {
            long until = now + (n == 1 ? 7 * 20 : 4 * 20);
            for (Mob m : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(FEAR_RANGE), GuardHorn::affected)) {
                synchronized (FEAR) { FEAR.put(m, until); }
                MinerSenses.forceTarget(m, null);
                flee(m, player.position());
                scared++;
            }
            level.sendParticles(ParticleTypes.SONIC_BOOM, player.getX(), player.getY() + 1.4, player.getZ(), 1, 0, 0, 0, 0);
        } else {
            for (Mob m : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(RAGE_RANGE), GuardHorn::affected)) {
                synchronized (FEAR) { FEAR.remove(m); }
                MinerSenses.forceTarget(m, player);
                m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30 * 20, 0));
                m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 30 * 20, 0));
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, m.getX(), m.getY() + m.getBbHeight() + 0.3, m.getZ(), 3, 0.3, 0.2, 0.3, 0);
                enraged++;
            }
        }
        try {
            com.example.soundattract.tracking.SoundTracker.addSound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0).value(),
                    player.blockPosition(), level.dimension().location().toString(), CALL_RANGE, 10.0, 200, "tldb:guard_horn");
        } catch (RuntimeException | LinkageError ignored) {
        }
        player.getCooldowns().addCooldown(horn.getItem(), COOLDOWN);
        com.mojang.logging.LogUtils.getLogger().info("[tldb] рог стража: {}-й за 10 мин, в страхе {}, в ярости {}", n, scared, enraged);
    }

    /** Сколько раз игрок трубил за последние 10 минут. */
    public static int recentBlows(UUID player, long now) {
        Deque<Long> q = BLOWS.get(player);
        if (q == null) return 0;
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() > MEMORY) q.pollFirst();
            return q.size();
        }
    }

    /**
     * Вид рога по готовности (ресурс-пак tldb_ru, custom_model_data): 1 — обычный (трубил 0 раз за 10 мин: страх 7 с),
     * 2 — бледный (1 раз: следующий — страх 4 с), 3 — красный (2+: следующий — ярость). Откатывается по мере того,
     * как старые трубления уходят за 10 минут.
     */
    public static void updateLook(Player holder, ItemStack horn, long now) {
        int n = recentBlows(holder.getUUID(), now);
        int want = n == 0 ? 1 : n == 1 ? 2 : 3;
        net.minecraft.world.item.component.CustomModelData cur = horn.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
        if (cur == null || cur.value() != want)
            horn.set(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(want));
    }

    private static boolean affected(Mob m) {
        return m.isAlive() && m instanceof Enemy && !(m instanceof CaveDwellerEntity);
    }

    private static void flee(Mob m, Vec3 from) {
        if (m instanceof Creeper c) c.setSwellDir(-1);
        if (m instanceof PathfinderMob pm) {
            Vec3 to = DefaultRandomPos.getPosAway(pm, 16, 7, from);
            if (to != null) pm.getNavigation().moveTo(to.x, to.y, to.z, 1.4);
        }
    }

    /** Каждый тик моба (Mob.serverAiStep, до целей). */
    public static State tick(Mob m) {
        if (FEAR.isEmpty()) return State.NONE;
        Long until;
        synchronized (FEAR) { until = FEAR.get(m); }
        if (until == null) return State.NONE;
        if (m.level().getGameTime() > until) {
            synchronized (FEAR) { FEAR.remove(m); }
            return State.ENDED;
        }
        if (m.getTarget() != null) MinerSenses.forceTarget(m, null);
        if (m instanceof Creeper c) c.setSwellDir(-1);
        if (m.getNavigation().isDone()) {
            Player p = m.level().getNearestPlayer(m, 32);
            if (p != null) flee(m, p.position());
        }
        return State.FEARED;
    }
}
