package pewdoloco.tldb.mixin;

import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.EnchantCap;
import pewdoloco.tldb.BardBow;

/** Наковальня: результат с лишними зачарованиями не выдаётся (стоимость-метка → свой текст на экране). */
@Mixin(value = AnvilMenu.class, remap = false)
public abstract class EnchantCapAnvilMixin {
    @Shadow(remap = false) @Final private DataSlot cost;

    @Inject(method = "createResult", at = @At("TAIL"), remap = false)
    private void tldb$cap(CallbackInfo ci) {
        AnvilMenu self = (AnvilMenu) (Object) this;
        ItemStack out = self.getSlot(2).getItem();
        if (out.isEmpty()) return;
        // Block adding Infinity even in creative; preserve repair/rename of legacy enchanted bows.
        ItemStack in = self.getSlot(0).getItem();
        var before = in.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        var after = out.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (var enchantment : after.keySet()) {
            if (BardBow.forbidsEnchantment(out, enchantment) && after.getLevel(enchantment) > before.getLevel(enchantment)) {
                self.getSlot(2).set(ItemStack.EMPTY);
                cost.set(EnchantCap.BARD_INFINITY_SENTINEL);
                return;
            }
        }
        int n = EnchantCap.count(out);
        if (n <= EnchantCap.MAX || n <= EnchantCap.count(self.getSlot(0).getItem())) return;
        self.getSlot(2).set(ItemStack.EMPTY);
        cost.set(EnchantCap.SENTINEL);
    }
}
