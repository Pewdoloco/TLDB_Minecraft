package pewdoloco.tldb.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.EnchantCap;

/**
 * Экран наковальни при пределе зачарований — «Больше рун не уместить» справа под стрелкой (там, где стоимость).
 * В выживании — вместо «Слишком дорого!»; в творческом ваниль эту строку не рисует, поэтому рисуем сами.
 */
@Mixin(value = AnvilScreen.class, remap = false)
public abstract class EnchantCapAnvilScreenMixin {
    @org.spongepowered.asm.mixin.Unique private static final Component TLDB$TEXT = Component.literal("Больше рун не уместить");
    @org.spongepowered.asm.mixin.Unique private static final Component TLDB$BARD = Component.literal("Бесконечность недоступна");

    @org.spongepowered.asm.mixin.Unique
    private static Component tldb$message(int cost) {
        if (cost == EnchantCap.SENTINEL) return TLDB$TEXT;
        if (cost == EnchantCap.BARD_INFINITY_SENTINEL) return TLDB$BARD;
        return null;
    }

    @Redirect(method = "renderLabels", remap = false, at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC, remap = false,
            target = "Lnet/minecraft/client/gui/screens/inventory/AnvilScreen;TOO_EXPENSIVE_TEXT:Lnet/minecraft/network/chat/Component;"))
    private Component tldb$capText() {
        AnvilScreen self = (AnvilScreen) (Object) this;
        Component message = tldb$message(self.getMenu().getCost());
        return message != null ? message : Component.translatable("container.repair.expensive");
    }

    @Inject(method = "renderLabels", at = @At("TAIL"), remap = false)
    private void tldb$creativeText(GuiGraphics g, int mouseX, int mouseY, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        AnvilScreen self = (AnvilScreen) (Object) this;
        Component message = tldb$message(self.getMenu().getCost());
        if (mc.player == null || !mc.player.getAbilities().instabuild || message == null) return;
        Font font = mc.font;
        int right = 176 - 8;
        int x = right - font.width(message) - 2;
        g.fill(x - 2, 67, right, 79, 0x4F000000);
        g.drawString(font, message, x, 69, 0xFF6060);
    }
}
