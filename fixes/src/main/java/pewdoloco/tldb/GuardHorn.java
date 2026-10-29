package pewdoloco.tldb;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * «Рог стража» (уникальная находка, рог козы, custom_data tldb_unique:"guard_horn") — кнопка паники.
 * Протрубил: враждебные мобы в 16 блоках на 7 с в ужасе бегут прочь (цель сброшена, криперы гасят запал);
 * но звук рога уходит в Attract to Sound на 100 блоков — все, кто дальше, идут на него, когда страх пройдёт.
 * Cave Dweller не боится. Перезарядка 60 с (на все рога козы у игрока — так устроены кулдауны).
 */
public final class GuardHorn {
    public static final String ID = "guard_horn";
    private static final double FEAR_RANGE = 16;
    private static final int FEAR_TICKS = 7 * 20;
    private static final double CALL_RANGE = 100;
    private static final int COOLDOWN = 60 * 20;
    private static final Map<Mob, Long> FEAR = new WeakHashMap<>();

    private GuardHorn() {}

    public static boolean is(ItemStack s) {
        return ID.equals(UniqueLoot.idOf(s));
    }

    /** После успешного использования рога (InstrumentItem.use). */
    public static void blown(ServerLevel level, Player player, ItemStack horn) {
        long until = level.getGameTime() + FEAR_TICKS;
        for (Mob m : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(FEAR_RANGE),
                m -> m.isAlive() && m instanceof Enemy && !(m instanceof CaveDwellerEntity))) {
            synchronized (FEAR) { FEAR.put(m, until); }
            scare(m, player.position());
        }
        level.sendParticles(ParticleTypes.SONIC_BOOM, player.getX(), player.getY() + 1.4, player.getZ(), 1, 0, 0, 0, 0);
        try {
            com.example.soundattract.tracking.SoundTracker.addSound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0).value(),
                    player.blockPosition(), level.dimension().location().toString(), CALL_RANGE, 10.0, 200, "tldb:guard_horn");
        } catch (RuntimeException | LinkageError ignored) {
        }
        player.getCooldowns().addCooldown(horn.getItem(), COOLDOWN);
    }

    private static void scare(Mob m, Vec3 from) {
        MinerSenses.forceTarget(m, null);
        if (m instanceof Creeper c) c.setSwellDir(-1);
        if (m instanceof PathfinderMob pm) {
            Vec3 to = DefaultRandomPos.getPosAway(pm, 16, 7, from);
            if (to != null) pm.getNavigation().moveTo(to.x, to.y, to.z, 1.4);
        }
    }

    /** Каждый тик моба (Mob.serverAiStep): пока страшно — без цели и прочь. true — моб в страхе (чутьё не работает). */
    public static boolean tick(Mob m) {
        if (FEAR.isEmpty()) return false;
        Long until;
        synchronized (FEAR) { until = FEAR.get(m); }
        if (until == null) return false;
        if (m.level().getGameTime() > until) {
            synchronized (FEAR) { FEAR.remove(m); }
            return false;
        }
        if (m.getTarget() != null) MinerSenses.forceTarget(m, null);
        if (m instanceof Creeper c) c.setSwellDir(-1);
        if (m.getNavigation().isDone() && (m.tickCount + m.getId()) % 10 == 0) {
            Player p = m.level().getNearestPlayer(m, 24);
            if (p != null) scare(m, p.position());
        }
        return true;
    }
}
