package pewdoloco.tldb.mixin.client;

import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import pewdoloco.tldb.EnchantCap;

/** Экран наковальни: при пределе зачарований вместо «Слишком дорого!» — «Больше рун не уместить». */
@Mixin(value = AnvilScreen.class, remap = false)
public abstract class EnchantCapAnvilScreenMixin {
    @Redirect(method = "renderLabels", remap = false, at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC, remap = false,
            target = "Lnet/minecraft/client/gui/screens/inventory/AnvilScreen;TOO_EXPENSIVE_TEXT:Lnet/minecraft/network/chat/Component;"))
    private Component tldb$capText() {
        AnvilScreen self = (AnvilScreen) (Object) this;
        if (self.getMenu().getCost() == EnchantCap.SENTINEL) return Component.literal("Больше рун не уместить");
        return Component.translatable("container.repair.expensive");
    }
}
