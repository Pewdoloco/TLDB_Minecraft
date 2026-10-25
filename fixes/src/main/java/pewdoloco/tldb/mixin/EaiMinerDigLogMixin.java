package pewdoloco.tldb.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Отладка: журнал цели «копать к цели» в лог сервера для мобов с тегом tldb.dig_log
 * (/tag @e[...] add tldb.dig_log). Пишет запуск/остановку, выбранные блоки, прогресс и какое условие
 * продолжения копания у Enhanced AI не выполнено.
 */
@Mixin(targets = "insane96mcp.enhancedai.module.mobs.miner.MineTowardsTargetGoal", remap = false)
public abstract class EaiMinerDigLogMixin {
    @Unique private static final Logger TLDB_LOG = LogUtils.getLogger();
    @Shadow(remap = false) @Final private Mob miner;
    @Shadow(remap = false) @Final private List<BlockPos> targetBlocks;
    @Shadow(remap = false) @Final private double reachDistance;
    @Shadow(remap = false) private LivingEntity target;
    @Shadow(remap = false) private BlockState blockState;
    @Shadow(remap = false) private Path path;
    @Shadow(remap = false) private int tickToBreak;
    @Shadow(remap = false) private int breakingTick;

    @Unique
    private boolean tldb$log() {
        return miner.getTags().contains("tldb.dig_log");
    }

    @Unique
    private void tldb$p(String s) {
        TLDB_LOG.info("[tldb dig {} t={}] {}", miner.getId(), miner.level().getGameTime(), s);
    }

    @Inject(method = "canUse", at = @At("RETURN"), remap = false)
    private void tldb$logCanUse(CallbackInfoReturnable<Boolean> cir) {
        if (!tldb$log() || miner.level().getGameTime() % 20 != 0) return;
        LivingEntity t = miner.getTarget();
        tldb$p("canUse=" + cir.getReturnValue() + " target=" + (t == null ? "-" : t.getType().getDescriptionId())
                + " navDone=" + miner.getNavigation().isDone() + " pos=" + miner.blockPosition().toShortString());
    }

    @Inject(method = "start", at = @At("TAIL"), remap = false)
    private void tldb$logStart(CallbackInfo ci) {
        if (!tldb$log()) return;
        tldb$p("start blocks=" + targetBlocks.stream().map(b -> b.toShortString() + ":" + miner.level().getBlockState(b).getBlock().getDescriptionId()).toList()
                + " ticksToBreak=" + tickToBreak + " path=" + (path == null ? "null" : "dist=" + path.getDistToTarget()));
    }

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void tldb$logTick(CallbackInfo ci) {
        if (tldb$log() && breakingTick % 10 == 0)
            tldb$p("tick " + breakingTick + "/" + tickToBreak + " block=" + (targetBlocks.isEmpty() ? "-" : targetBlocks.get(0).toShortString()));
    }

    @Inject(method = "stop", at = @At("HEAD"), remap = false)
    private void tldb$logStop(CallbackInfo ci) {
        if (!tldb$log()) return;
        StringBuilder why = new StringBuilder();
        if (targetBlocks.isEmpty()) why.append(" список-пуст");
        else {
            BlockPos b = targetBlocks.get(0);
            if (target == null || !target.isAlive()) why.append(" нет-цели");
            if (b.distSqr(miner.blockPosition()) >= reachDistance * reachDistance) why.append(" далеко(").append(b.distSqr(miner.blockPosition())).append(")");
            if (!miner.getNavigation().isDone()) why.append(" навигация-идёт");
            if (miner.level().getBlockState(b).isAir()) why.append(" блок-уже-воздух");
            if (path == null) why.append(" путь-null");
            else if (path.getDistToTarget() <= 1.5 && target != null && miner.hasLineOfSight(target)) why.append(" цель-рядом-и-видна");
        }
        tldb$p("stop after " + breakingTick + "/" + tickToBreak + ":" + (why.length() == 0 ? " (canBreakBlock=false или вытеснена другой целью)" : why));
    }
}
