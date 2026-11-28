package pewdoloco.tldb.mixin.client;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.UnderwaterHandLight;

/** Filter held light, preserving Lamb's own intensity and all dry-land behaviour. */
@Pseudo
@Mixin(targets = "dev.lambdaurora.lambdynlights.LambDynLights", remap = false)
public abstract class UnderwaterHeldLightMixin {
    @Shadow(remap = false)
    public static int getLuminanceFromItemStack(ItemStack stack, boolean submerged) { throw new AssertionError(); }

    @Inject(method = "getLivingEntityLuminanceFromItems", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$underwaterHands(LivingEntity entity, CallbackInfoReturnable<Integer> result) {
        if (!UnderwaterHandLight.submerged(entity)) return;
        int light = 0;
        for (var stack : entity.getHandSlots()) {
            if (UnderwaterHandLight.allowed(stack)) light = Math.max(light, getLuminanceFromItemStack(stack, true));
        }
        result.setReturnValue(light);
    }
}
