package pewdoloco.tldb.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.BardBow;

import java.util.function.Predicate;

/**
 * Какие стрелы берёт оружие (версии NeoForge с предметом — их вызывает Player.getProjectile):
 * чёрная стрела подходит только Луку Барда и только когда он готов; иначе берутся обычные.
 */
@Mixin(value = ProjectileWeaponItem.class, remap = false)
public abstract class BardBowAmmoMixin {
    @Inject(method = "getSupportedHeldProjectiles(Lnet/minecraft/world/item/ItemStack;)Ljava/util/function/Predicate;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void tldb$held(ItemStack weapon, CallbackInfoReturnable<Predicate<ItemStack>> cir) {
        cir.setReturnValue(cir.getReturnValue().and(s -> BardBow.allows(weapon, s)));
    }

    @Inject(method = "getAllSupportedProjectiles(Lnet/minecraft/world/item/ItemStack;)Ljava/util/function/Predicate;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void tldb$all(ItemStack weapon, CallbackInfoReturnable<Predicate<ItemStack>> cir) {
        cir.setReturnValue(cir.getReturnValue().and(s -> BardBow.allows(weapon, s)));
    }
}
