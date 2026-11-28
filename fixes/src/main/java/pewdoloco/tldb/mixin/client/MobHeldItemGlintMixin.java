package pewdoloco.tldb.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.client.HeldItemGlintContext;

/** Only the renderer's visual decision; ItemStack and its global hasFoil remain untouched. */
@Mixin(value = ItemRenderer.class, remap = false)
public abstract class MobHeldItemGlintMixin {
    @ModifyExpressionValue(method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hasFoil()Z"))
    private boolean tldb$heldFoil(boolean original) { return HeldItemGlintContext.allow(original); }
}
