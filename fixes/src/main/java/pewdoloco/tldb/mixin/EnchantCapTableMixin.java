package pewdoloco.tldb.mixin;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.EnchantCap;

import java.util.ArrayList;
import java.util.List;

/** Стол зачарований: не больше EnchantCap.MAX зачарований (и в подсказке, и в результате). */
@Mixin(value = EnchantmentMenu.class, remap = false)
public abstract class EnchantCapTableMixin {
    @Inject(method = "getEnchantmentList", at = @At("RETURN"), cancellable = true, remap = false)
    private void tldb$cap(RegistryAccess access, ItemStack stack, int slot, int cost,
                          CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> list = new ArrayList<>(cir.getReturnValue());
        EnchantCap.trim(list);
        cir.setReturnValue(list);
    }
}
