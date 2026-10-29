package pewdoloco.tldb.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.UniqueGuard;

/** Вещи с флагом tldb_no_enchant (клинок) не принимает стол зачарований. */
@Mixin(value = Item.class, remap = false)
public abstract class UniqueEnchantGuardMixin {
    @Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$noEnchant(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (UniqueGuard.noEnchant(stack)) cir.setReturnValue(false);
    }
}
