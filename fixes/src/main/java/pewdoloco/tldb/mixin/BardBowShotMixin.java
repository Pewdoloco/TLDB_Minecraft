package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.BardBow;

/** Выстрел Лука Барда чёрной стрелой (BardBow.onShot). */
@Mixin(value = ProjectileWeaponItem.class, remap = false)
public abstract class BardBowShotMixin {
    @Inject(method = "createProjectile", at = @At("RETURN"), remap = false)
    private void tldb$blackArrow(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean crit,
                                 CallbackInfoReturnable<Projectile> cir) {
        BardBow.onShot(level, shooter, weapon, ammo, cir.getReturnValue());
    }
}
