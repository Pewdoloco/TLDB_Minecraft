package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.gmail.rohzek.divegear.armor.SNetherDiveGear", remap = false)
public abstract class SimpleLavaGearMixin {
    @Inject(method = "inventoryTick", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$disabled(ItemStack stack, Level level, Entity entity, int slot, boolean selected, CallbackInfo ci) {
        ci.cancel();
    }
}
