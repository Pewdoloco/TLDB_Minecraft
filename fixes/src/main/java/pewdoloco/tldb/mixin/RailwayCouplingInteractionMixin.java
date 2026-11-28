package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.RailwayArmor;
import pewdoloco.tldb.RailwayCouplings;

@Mixin(value = Player.class, remap = false)
public abstract class RailwayCouplingInteractionMixin {
    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void tldb$selectCoupling(Entity target, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        var user = (Player) (Object) this;
        if (user.isSpectator() || !(target instanceof AbstractMinecart cart)) return;
        var held = user.getItemInHand(hand);
        if (user.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND && cart instanceof MinecartFurnace engine
                && RailwayArmor.handles(held)) {
            if (user instanceof ServerPlayer player) RailwayArmor.interact(engine, player, held);
            cir.setReturnValue(InteractionResult.sidedSuccess(user.level().isClientSide));
            return;
        }
        if (!held.is(Items.CHAIN)) return;
        if (user instanceof ServerPlayer player) RailwayCouplings.interact(player, player.serverLevel(), cart);
        cir.setReturnValue(InteractionResult.sidedSuccess(user.level().isClientSide));
    }
}
