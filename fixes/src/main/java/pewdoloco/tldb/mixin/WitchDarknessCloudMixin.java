package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.GameplayModules;

@Mixin(value = AreaEffectCloud.class, remap = false)
public abstract class WitchDarknessCloudMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean tldb$applyWitchDarkness(LivingEntity target, MobEffectInstance effect, Entity source,
                                           Operation<Boolean> original) {
        if (effect.getEffect().equals(MobEffects.DARKNESS) && source.getTags().contains("tldb.witch_darkness")
                && (!(target instanceof ServerPlayer) || !(source.level() instanceof ServerLevel level)
                || !GameplayModules.enabled(level, "#witch_darkness"))) {
            return false;
        }
        return original.call(target, effect, source);
    }
}
