package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.MinersWatch;

import java.util.List;

/** Наблюдение: шахтёр сломал блок, копая к звуку (Attract to Sound). */
@Mixin(targets = "com.example.soundattract.ai.BlockBreakerPosGoal", remap = false)
public abstract class SoundAttractBreakReportMixin {
    @Shadow(remap = false) @Final private Mob miner;
    @Shadow(remap = false) @Final private List<BlockPos> targetBlocks;
    @Shadow(remap = false) private BlockState blockState;

    @Inject(method = "tick", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/level/Level;destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;)Z"))
    private void tldb$reportBreak(CallbackInfo ci) {
        if (!targetBlocks.isEmpty() && MinersWatch.isWatchedMiner(miner))
            MinersWatch.reportBreak(miner, targetBlocks.get(0), blockState, "на звук");
    }
}
