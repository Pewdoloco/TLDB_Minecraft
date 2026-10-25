package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Door Knocker: после стука за дверью кто-то быстро убегает — серия звуков шагов по ту сторону двери,
 * удаляющаяся от игрока и затихающая. Звук шага — от блока под ногами «бегущего»; упёрся в стену — шаги обрываются.
 */
public final class FootstepsAway {
    private static final int STEPS = 8;
    private static final int INTERVAL = 4;      // тиков между шагами — бег
    private static final int START_DELAY = 22;  // после звука стука
    private static final double STRIDE = 0.9;

    private static final class Run {
        final ServerLevel level;
        final Vec3 dir;
        Vec3 at;
        int left = STEPS;
        long next;

        Run(ServerLevel level, Vec3 at, Vec3 dir, long next) {
            this.level = level;
            this.at = at;
            this.dir = dir;
            this.next = next;
        }
    }

    private static final List<Run> RUNS = new ArrayList<>();

    private FootstepsAway() {}

    public static synchronized void schedule(ServerLevel level, BlockPos door, Player player) {
        Vec3 c = Vec3.atBottomCenterOf(door);
        Vec3 d = new Vec3(c.x - player.getX(), 0, c.z - player.getZ());
        if (d.lengthSqr() < 1e-4) {
            double a = level.random.nextDouble() * Math.PI * 2;
            d = new Vec3(Math.cos(a), 0, Math.sin(a));
        }
        d = d.normalize();
        RUNS.add(new Run(level, c.add(d.scale(1.0)), d, level.getGameTime() + START_DELAY));
    }

    /** Из ServerLevel.tick. */
    public static synchronized void tick(ServerLevel level) {
        if (RUNS.isEmpty()) return;
        long now = level.getGameTime();
        for (Iterator<Run> it = RUNS.iterator(); it.hasNext(); ) {
            Run r = it.next();
            if (r.level != level || now < r.next) continue;
            if (!step(r) || --r.left <= 0) it.remove();
            else r.next = now + INTERVAL;
        }
    }

    private static boolean step(Run r) {
        ServerLevel level = r.level;
        int i = STEPS - r.left;
        // Лёгкий зигзаг — шаги левой/правой.
        Vec3 side = new Vec3(-r.dir.z, 0, r.dir.x).scale(i % 2 == 0 ? 0.18 : -0.18);
        Vec3 p = r.at.add(side);
        BlockPos feet = BlockPos.containing(p.x, p.y + 0.1, p.z);
        // Ступенька вверх — можно; стена в рост — бег обрывается.
        if (solid(level, feet)) {
            if (solid(level, feet.above()) || solid(level, feet.above(2))) return false;
            feet = feet.above();
        }
        BlockPos ground = feet.below();
        for (int k = 0; k < 3 && !solid(level, ground); k++) ground = ground.below();
        if (solid(level, ground)) {
            BlockState gs = level.getBlockState(ground);
            SoundEvent snd = gs.getSoundType(level, ground, null).getStepSound();
            float vol = 0.9F * (1.0F - (float) i / (STEPS + 1));
            float pitch = 1.1F + level.random.nextFloat() * 0.2F;
            level.playSound(null, p.x, ground.getY() + 1, p.z, snd, SoundSource.NEUTRAL, vol, pitch);
            r.at = new Vec3(r.at.x, ground.getY() + 1, r.at.z);
        }
        r.at = r.at.add(r.dir.scale(STRIDE));
        return true;
    }

    private static boolean solid(ServerLevel level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
}
