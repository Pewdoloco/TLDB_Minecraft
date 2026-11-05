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
import pewdoloco.tldb.DeepEar;

import java.util.List;

/** «Ухо глубин»: каждый тик копания шахтёра (Enhanced AI) — кандидат на «удар кирки» для владельца уха. */
@Mixin(targets = "insane96mcp.enhancedai.module.mobs.miner.MineTowardsTargetGoal", remap = false)
public abstract class DeepEarMinerMixin {
    @Shadow(remap = false) @Final private Mob miner;
    @Shadow(remap = false) @Final private List<BlockPos> targetBlocks;
    @Shadow(remap = false) private BlockState blockState;
    @Shadow(remap = false) private int breakingTick;

    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private void tldb$deepEar(CallbackInfo ci) {
        if (breakingTick > 0 && !targetBlocks.isEmpty()) DeepEar.onDig(miner, targetBlocks.get(0), blockState);
    }
}
