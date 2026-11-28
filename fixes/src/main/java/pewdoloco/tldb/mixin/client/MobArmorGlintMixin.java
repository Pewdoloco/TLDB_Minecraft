package pewdoloco.tldb.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.client.MobArmorGlint;

/** Filter the overlay at its render call, without touching ItemStack.hasFoil globally. */
@Mixin(value = HumanoidArmorLayer.class, remap = false)
public abstract class MobArmorGlintMixin {
    @WrapOperation(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hasFoil()Z"))
    private boolean tldb$armorOverlay(ItemStack stack, Operation<Boolean> original,
                                     @Local(argsOnly = true) LivingEntity entity) {
        return MobArmorGlint.allow(entity, original.call(stack));
    }
}
