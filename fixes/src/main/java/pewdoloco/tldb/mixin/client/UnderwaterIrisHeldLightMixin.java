package pewdoloco.tldb.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.irisshaders.iris.api.v0.item.IrisItemLightProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.UnderwaterHandLight;

/** Apply the same rule before Iris merges the hands, including oldHandLight mode. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.IdMapUniforms$HeldItemSupplier", remap = false)
public abstract class UnderwaterIrisHeldLightMixin {
    @WrapOperation(method = {"update", "applyOldHandLighting"}, remap = false,
            at = @At(value = "INVOKE", target = "Lnet/irisshaders/iris/api/v0/item/IrisItemLightProvider;getLightEmission(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)I"))
    private int tldb$underwaterLight(IrisItemLightProvider provider, Player player, ItemStack stack,
                                   Operation<Integer> original) {
        if (player != null && UnderwaterHandLight.submerged(player) && !UnderwaterHandLight.allowed(stack)) return 0;
        return original.call(provider, player, stack);
    }
}
