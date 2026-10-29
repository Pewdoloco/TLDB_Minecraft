package pewdoloco.tldb.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.UniqueGuard;

import java.util.Objects;

/** Наковальня: вещь с флагом tldb_no_enchant не получает зачарований (переименовать и починить — можно). */
@Mixin(value = AnvilMenu.class, remap = false)
public abstract class UniqueAnvilGuardMixin {
    @Inject(method = "createResult", at = @At("TAIL"), remap = false)
    private void tldb$noEnchant(CallbackInfo ci) {
        AnvilMenu self = (AnvilMenu) (Object) this;
        ItemStack in = self.getSlot(0).getItem();
        ItemStack out = self.getSlot(2).getItem();
        if (out.isEmpty() || !UniqueGuard.noEnchant(in)) return;
        if (!Objects.equals(in.get(DataComponents.ENCHANTMENTS), out.get(DataComponents.ENCHANTMENTS)))
            self.getSlot(2).set(ItemStack.EMPTY);
    }
}
