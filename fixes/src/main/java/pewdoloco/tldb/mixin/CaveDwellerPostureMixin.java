package pewdoloco.tldb.mixin;

import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.DwellerPosture;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;
import pt.gif.cave_dweller.entity.MovementState;

/** TASK-0020 / BUG-0013 / BUG-0015. Uses the mod's existing synced state and original sizes. */
@Mixin(value = CaveDwellerEntity.class, remap = false)
public abstract class CaveDwellerPostureMixin {
    @Unique private Path tldb$posturePath;
    @Unique private MovementState tldb$pendingGrowth;

    @Inject(method = "updateMovementPosture", at = @At("HEAD"), remap = false)
    private void tldb$capturePath(Path path, CallbackInfo ci) { tldb$posturePath = path; }

    @Inject(method = "updateMovementPosture", at = @At("RETURN"), remap = false)
    private void tldb$releasePath(Path path, CallbackInfo ci) { tldb$posturePath = null; }

    @ModifyArg(method = "updateMovementPosture", at = @At(value = "INVOKE",
            target = "Lpt/gif/cave_dweller/entity/CaveDwellerEntity;setMovementState(Lpt/gif/cave_dweller/entity/MovementState;)V"),
            index = 0, remap = false)
    private MovementState tldb$physicalPosture(MovementState original) {
        CaveDwellerEntity self = (CaveDwellerEntity) (Object) this;
        if (self.level().isClientSide) return original;
        // Modify only this argument: upstream SPOTTED_ACCESSOR handling still executes.
        return DwellerPosture.choose(self, tldb$posturePath).state();
    }

    @Inject(method = "setMovementState", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$guardGrowth(MovementState requested, CallbackInfo ci) {
        CaveDwellerEntity self = (CaveDwellerEntity) (Object) this;
        if (self.level().isClientSide) return;
        tldb$pendingGrowth = null; // Every new explicit request supersedes an old blocked reset.
        if (DwellerPosture.expands(self, requested) && !DwellerPosture.clear(self, requested, self.position())) {
            tldb$pendingGrowth = requested;
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void tldb$retryReset(CallbackInfo ci) {
        CaveDwellerEntity self = (CaveDwellerEntity) (Object) this;
        if (self.level().isClientSide || tldb$pendingGrowth == null || self.getNavigation().getPath() != null) return;
        if (DwellerPosture.clear(self, tldb$pendingGrowth, self.position())) {
            MovementState requested = tldb$pendingGrowth;
            tldb$pendingGrowth = null;
            self.setMovementState(requested);
        }
    }
}
