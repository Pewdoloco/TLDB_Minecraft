package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.GameplayModules;

@Mixin(value = ThrownPotion.class, remap = false)
public abstract class WitchDarknessPotionMixin {
    @Unique private boolean tldb$darkness;

    @Inject(method = "onHit", at = @At("HEAD"))
    private void tldb$rollDarkness(HitResult hit, CallbackInfo ci) {
        ThrownPotion potion = (ThrownPotion) (Object) this;
        tldb$darkness = potion.level() instanceof ServerLevel level && potion.getOwner() instanceof Witch
                && GameplayModules.enabled(level, "#witch_darkness") && potion.getRandom().nextFloat() < 0.10F;
        if (tldb$darkness && !potion.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects()) {
            tldb$applyDarknessSplash(potion);
        }
    }

    @Inject(method = "applySplash", at = @At("HEAD"))
    private void tldb$darknessSplash(Iterable<MobEffectInstance> effects, Entity directHit, CallbackInfo ci) {
        if (!tldb$darkness) return;
        ThrownPotion potion = (ThrownPotion) (Object) this;
        tldb$applyDarknessSplash(potion);
    }

    @Unique
    private static void tldb$applyDarknessSplash(ThrownPotion potion) {
        var bounds = potion.getBoundingBox().inflate(4.0, 2.0, 4.0);
        for (ServerPlayer player : potion.level().getEntitiesOfClass(ServerPlayer.class, bounds)) {
            if (player.isAffectedByPotions() && potion.distanceToSqr(player) < 16.0) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120), potion);
            }
        }
    }

    @WrapOperation(method = "makeAreaOfEffectCloud", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean tldb$markDarknessCloud(Level level, Entity cloud, Operation<Boolean> original) {
        if (tldb$darkness && cloud instanceof AreaEffectCloud effectCloud) {
            effectCloud.addTag("tldb.witch_darkness");
            effectCloud.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120));
        }
        return original.call(level, cloud);
    }
}
