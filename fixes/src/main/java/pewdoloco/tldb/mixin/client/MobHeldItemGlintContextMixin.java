package pewdoloco.tldb.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import pewdoloco.tldb.client.HeldItemGlintContext;

@Mixin(value = ItemInHandRenderer.class, remap = false)
public abstract class MobHeldItemGlintContextMixin {
    @WrapMethod(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void tldb$heldOwner(LivingEntity owner, ItemStack stack, ItemDisplayContext display, boolean leftHand,
                                 PoseStack pose, MultiBufferSource buffers, int light, Operation<Void> original) {
        var previous = HeldItemGlintContext.owner();
        HeldItemGlintContext.set(owner);
        try { original.call(owner, stack, display, leftHand, pose, buffers, light); }
        finally { HeldItemGlintContext.set(previous); }
    }
}
