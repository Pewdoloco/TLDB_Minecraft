package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.DivingGear;

@Pseudo
@Mixin(targets = "com.gmail.rohzek.divegear.armor.SDiveGear", remap = false)
public abstract class SimpleDiveGearMixin {
    @Inject(method = "inventoryTick", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$once(ItemStack stack, Level level, Entity entity, int slot, boolean selected, CallbackInfo ci) {
        if (DivingGear.blocked(stack) || !(entity instanceof Player player) || !DivingGear.beginTick(player)) ci.cancel();
    }

    @Inject(method = "isEquipped", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$noDisabled(ItemStack stack, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (DivingGear.blocked(stack)) cir.setReturnValue(false);
    }

    @Inject(method = "damageTank", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$consume(ItemStack tank, Player player, CallbackInfo ci) {
        DivingGear.air(tank, player, false); ci.cancel();
    }

    @Inject(method = "repairTank", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$refill(ItemStack tank, Player player, CallbackInfo ci) {
        DivingGear.air(tank, player, true); ci.cancel();
    }

    @Inject(method = {"addFlyingAbility", "removeFlyingAbility"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$ordinarySwimming(Level level, Player player, CallbackInfo ci) { ci.cancel(); }
}
