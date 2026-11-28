package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.MinersWatch;

import java.util.function.BooleanSupplier;

/** Раз в секунду — наблюдение за шахтёрами (/function tldb:debug/miners_watch). */
@Mixin(value = ServerLevel.class, remap = false)
public abstract class MinersWatchMixin {
    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void tldb$minersWatch(BooleanSupplier hasTime, CallbackInfo ci) {
        MinersWatch.tick((ServerLevel) (Object) this);
        pewdoloco.tldb.FootstepsAway.tick((ServerLevel) (Object) this);
        pewdoloco.tldb.CreepersWatch.tick((ServerLevel) (Object) this);
        pewdoloco.tldb.SkeletonSquadsWatch.tick((ServerLevel) (Object) this);
        pewdoloco.tldb.DwellerBlade.tick((ServerLevel) (Object) this);
        pewdoloco.tldb.Phial.tick((ServerLevel) (Object) this);
        pewdoloco.tldb.MountainHeart.tick((ServerLevel) (Object) this);
        pewdoloco.tldb.HeartStashes.tick((ServerLevel) (Object) this);
        pewdoloco.tldb.HeartDetonation.tick((ServerLevel) (Object) this); // модуль: выключатель #heart_detonation tldb.modules
    }
}
