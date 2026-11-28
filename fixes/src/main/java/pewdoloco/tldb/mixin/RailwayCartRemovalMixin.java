package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.RailwayCouplings;

@Mixin(value = Entity.class, remap = false)
public abstract class RailwayCartRemovalMixin {
    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void tldb$removeCouplings(Entity.RemovalReason reason, CallbackInfo ci) {
        if (!(reason.shouldDestroy() || reason == Entity.RemovalReason.CHANGED_DIMENSION)) return;
        if ((Object) this instanceof AbstractMinecart cart && cart.level() instanceof ServerLevel level) {
            RailwayCouplings.removeCart(cart, level);
        }
    }
}
