package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Шахтёр Enhanced AI копает, только пока у него есть цель. Скрытность Attract to Sound снимает цель через ~10 с без
 * прямой видимости — и шахтёр бросает тоннель, стоит игроку застроиться. Даём шахтёру память: ещё 30 с после потери
 * цели он продолжает рыть к тому, за кем гнался (если тот жив, рядом и не в творческом).
 */
@Mixin(targets = "insane96mcp.enhancedai.module.mobs.miner.MineTowardsTargetGoal", remap = false)
public abstract class EaiMinerMemoryMixin {
    @Unique private static final int TLDB_MEMORY_TICKS = 600;
    @Unique private static final double TLDB_MEMORY_RANGE_SQR = 48 * 48;
    @Unique private LivingEntity tldb$remembered;
    @Unique private long tldb$seenAt;

    @Redirect(method = "*", remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getTarget()Lnet/minecraft/world/entity/LivingEntity;", remap = false))
    private LivingEntity tldb$targetOrMemory(Mob mob) {
        LivingEntity real = mob.getTarget();
        long now = mob.level().getGameTime();
        if (real != null) {
            tldb$remembered = real;
            tldb$seenAt = now;
            return real;
        }
        LivingEntity mem = tldb$remembered;
        if (mem != null && mem.isAlive() && mem.level() == mob.level() && now - tldb$seenAt <= TLDB_MEMORY_TICKS
                && mob.distanceToSqr(mem) <= TLDB_MEMORY_RANGE_SQR
                && !(mem instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            return mem;
        }
        tldb$remembered = null;
        return null;
    }
}
