package pewdoloco.tldb.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.client.HeldItemGlintContext;

/** Vanilla shields and held tridents use this separate renderer. */
@Mixin(value = BlockEntityWithoutLevelRenderer.class, remap = false)
public abstract class MobSpecialHeldItemGlintMixin {
    @ModifyExpressionValue(method = "renderByItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hasFoil()Z"))
    private boolean tldb$specialFoil(boolean original) { return HeldItemGlintContext.allow(original); }
}
