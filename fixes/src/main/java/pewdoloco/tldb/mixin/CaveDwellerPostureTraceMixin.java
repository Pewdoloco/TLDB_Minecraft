package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.DwellerPilot;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;
import pt.gif.cave_dweller.entity.MovementState;

/** TASK-0020 / TEST-0028: observe the ORIGINAL decision; never change a return value/state. */
@Mixin(value = CaveDwellerEntity.class, remap = false)
public abstract class CaveDwellerPostureTraceMixin {
    @Unique private boolean tldb$insidePosture;

    @Inject(method = "updateMovementPosture", at = @At("HEAD"), remap = false)
    private void tldb$postureBegin(Path path, CallbackInfo ci) {
        tldb$insidePosture = true;
    }

    @Inject(method = "updateMovementPosture", at = @At("RETURN"), remap = false)
    private void tldb$postureEnd(Path path, CallbackInfo ci) {
        tldb$insidePosture = false;
    }

    @Inject(method = "computeGapHeight", at = @At("RETURN"), remap = false)
    private void tldb$gap(BlockPos previous, BlockPos next, CallbackInfoReturnable<Integer> cir) {
        DwellerPilot.postureGap((CaveDwellerEntity) (Object) this, previous, next, cir.getReturnValue());
    }

    @Inject(method = "setMovementState", at = @At("HEAD"), remap = false)
    private void tldb$request(MovementState requested, CallbackInfo ci) {
        DwellerPilot.postureRequest((CaveDwellerEntity) (Object) this, requested, tldb$insidePosture);
    }
}
