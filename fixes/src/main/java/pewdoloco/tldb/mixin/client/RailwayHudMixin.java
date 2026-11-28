package pewdoloco.tldb.mixin.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.RailwayNotices;

@Mixin(value = Gui.class, remap = false)
public abstract class RailwayHudMixin {
    @Shadow public int leftHeight;
    @Shadow public int rightHeight;
    @Shadow public abstract int getGuiTicks();
    @Shadow public abstract Font getFont();

    @Unique private Component tldb$fuelNotice;
    @Unique private int tldb$fuelUntil;
    @Unique private Component tldb$couplingNotice;
    @Unique private int tldb$couplingUntil;

    @Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void tldb$receiveNotice(Component message, boolean animated, CallbackInfo ci) {
        if (!(message.getContents() instanceof TranslatableContents contents)) return;
        switch (contents.getKey()) {
            case RailwayNotices.FUEL -> {
                tldb$fuelNotice = message;
                tldb$fuelUntil = getGuiTicks() + 70;
            }
            case RailwayNotices.COUPLING -> {
                tldb$couplingNotice = message;
                tldb$couplingUntil = getGuiTicks() + 90;
            }
            default -> { return; }
        }
        ci.cancel();
    }

    @Inject(method = "renderOverlayMessage", at = @At("TAIL"))
    private void tldb$renderNotices(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        int overlayHeight = Math.max(68, Math.max(leftHeight, rightHeight) + 9);
        int y = graphics.guiHeight() - overlayHeight - 17;
        if (tldb$fuelNotice != null && getGuiTicks() < tldb$fuelUntil) {
            y = tldb$drawNotice(graphics, tldb$fuelNotice, y);
        }
        if (tldb$couplingNotice != null && getGuiTicks() < tldb$couplingUntil) {
            tldb$drawNotice(graphics, tldb$couplingNotice, y);
        }
    }

    @Unique
    private int tldb$drawNotice(GuiGraphics graphics, Component notice, int y) {
        Font font = getFont();
        var lines = font.split(notice, Math.max(1, graphics.guiWidth() - 16));
        int lineHeight = font.lineHeight + 4;
        int backdrop = Minecraft.getInstance().options.getBackgroundColor(0.0f);
        int lineY = y - (lines.size() - 1) * lineHeight;
        for (var line : lines) {
            int width = font.width(line);
            int x = (graphics.guiWidth() - width) / 2;
            if (backdrop != 0) graphics.fill(x - 2, lineY - 2, x + width + 2, lineY + font.lineHeight + 1, backdrop);
            graphics.drawString(font, line, x, lineY, 0xffffffff, true);
            lineY += lineHeight;
        }
        return y - lines.size() * lineHeight;
    }

    @Inject(method = "onDisconnected", at = @At("HEAD"))
    private void tldb$clearNotices(CallbackInfo ci) {
        tldb$fuelNotice = null;
        tldb$couplingNotice = null;
    }
}
