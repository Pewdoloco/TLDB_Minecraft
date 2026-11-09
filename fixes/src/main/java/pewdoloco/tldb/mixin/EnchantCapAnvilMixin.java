package pewdoloco.tldb.mixin;

import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.EnchantCap;

/** Наковальня: результат с лишними зачарованиями не выдаётся (стоимость-метка → свой текст на экране). */
@Mixin(value = AnvilMenu.class, remap = false)
public abstract class EnchantCapAnvilMixin {
    @Shadow(remap = false) @Final private DataSlot cost;

    @Inject(method = "createResult", at = @At("TAIL"), remap = false)
    private void tldb$cap(CallbackInfo ci) {
        AnvilMenu self = (AnvilMenu) (Object) this;
        ItemStack out = self.getSlot(2).getItem();
        if (out.isEmpty()) return;
        int n = EnchantCap.count(out);
        if (n <= EnchantCap.MAX || n <= EnchantCap.count(self.getSlot(0).getItem())) return;
        self.getSlot(2).set(ItemStack.EMPTY);
        cost.set(EnchantCap.SENTINEL);
    }
}
