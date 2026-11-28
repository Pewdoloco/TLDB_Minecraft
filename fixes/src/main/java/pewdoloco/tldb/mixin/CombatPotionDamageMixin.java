package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.projectile.ThrownPotion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.GameplayModules;

@Mixin(targets = "net.minecraft.world.effect.HealOrHarmMobEffect", remap = false)
public abstract class CombatPotionDamageMixin {
    @Shadow private boolean isHarm;

    @Inject(method = "applyInstantenousEffect", at = @At("HEAD"), cancellable = true)
    private void tldb$boostPlayerPotions(Entity directSource, Entity owner, LivingEntity target,
                                         int amplifier, double intensity, CallbackInfo ci) {
        if (isHarm && target instanceof Mob && target.level() instanceof ServerLevel level
                && owner instanceof ServerPlayer
                && (directSource instanceof ThrownPotion || directSource instanceof AreaEffectCloud)
                && GameplayModules.enabled(level, "#combat_potions")) {
            int damage = (int) (intensity * (6 << amplifier) + 0.5);
            if (damage > 0) {
                // Endermen dodge bottles. Damage from the splash itself uses the same indirect magic type.
                Entity damageOrigin = target instanceof EnderMan && directSource instanceof ThrownPotion ? owner : directSource;
                target.hurt(target.damageSources().indirectMagic(damageOrigin, owner), damage * 1.5F);
            }
            ci.cancel();
        }
    }
}
