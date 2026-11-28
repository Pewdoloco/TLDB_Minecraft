package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.GameplayModules;

@Mixin(value = ElytraItem.class, remap = false)
public abstract class DecorativeElytraMixin {
    @ModifyReturnValue(method = "canElytraFly", at = @At("RETURN"))
    private boolean tldb$decorativeElytra(boolean allowed, ItemStack stack, LivingEntity wearer) {
        return allowed && (!(wearer.level() instanceof ServerLevel level)
                || !GameplayModules.enabled(level, "#decorative_elytra"));
    }
}
