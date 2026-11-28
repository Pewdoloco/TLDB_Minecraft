package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.GameplayModules;
import pewdoloco.tldb.RailwayCouplings;
import pewdoloco.tldb.RailwayRam;

@Mixin(value = AbstractMinecart.class, remap = false)
public abstract class RailwayMinecartMixin {
    @WrapOperation(method = "moveMinecartOnRail", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/vehicle/AbstractMinecart;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"))
    private void tldb$moveCoupledCart(AbstractMinecart cart, MoverType type, Vec3 movement, Operation<Void> original) {
        if (cart.level() instanceof ServerLevel level && GameplayModules.enabled(level, "#railway")) {
            movement = RailwayCouplings.limitStretch(cart, level, movement);
            RailwayRam.clearAhead(cart, level, movement);
        }
        original.call(cart, type, movement);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;startRiding(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean tldb$avoidScoopingHostile(Entity rider, Entity vehicle, Operation<Boolean> original) {
        if (vehicle instanceof AbstractMinecart cart && RailwayRam.handlesContact(cart, rider)) {
            return false;
        }
        return original.call(rider, vehicle);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;push(Lnet/minecraft/world/entity/Entity;)V"))
    private void tldb$deflectHostileCollision(Entity other, Entity vehicle, Operation<Void> original) {
        if (!(vehicle instanceof AbstractMinecart cart) || !RailwayRam.handlesContact(cart, other)) {
            original.call(other, vehicle);
        }
    }

    @Inject(method = "push", at = @At("HEAD"), cancellable = true)
    private void tldb$keepCoupledCartsFromPushing(Entity other, CallbackInfo ci) {
        var cart = (AbstractMinecart) (Object) this;
        if (RailwayRam.handlesContact(cart, other)) {
            ci.cancel();
            return;
        }
        if (other instanceof AbstractMinecart neighbor && cart.level() instanceof ServerLevel level
                && (RailwayCouplings.linked(cart, neighbor) || RailwayCouplings.linked(neighbor, cart))
                && GameplayModules.enabled(level, "#railway")) ci.cancel();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tldb$pullCoupledCart(CallbackInfo ci) {
        var cart = (AbstractMinecart) (Object) this;
        if (cart.level() instanceof ServerLevel level) RailwayCouplings.pull(cart, level);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void tldb$holdCoupledCart(CallbackInfo ci) {
        var cart = (AbstractMinecart) (Object) this;
        if (!(cart instanceof MinecartFurnace) && cart.level() instanceof ServerLevel level
                && GameplayModules.enabled(level, "#railway") && RailwayCouplings.heldOnTrack(cart, level)
                && RailwayCouplings.onTrack(level, cart.getCurrentRailPosition())) RailwayCouplings.stopHorizontal(cart);
    }

    @ModifyExpressionValue(method = "moveMinecartOnRail", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/vehicle/AbstractMinecart;getMaxSpeedWithRail()D"))
    private double tldb$straightTrackSpeed(double original, BlockPos track) {
        var cart = (AbstractMinecart) (Object) this;
        if (!RailwayCouplings.supports(cart)
                || !(cart.level() instanceof ServerLevel level)
                || !GameplayModules.enabled(level, "#railway")) {
            return original;
        }
        var state = level.getBlockState(track);
        if (!(state.getBlock() instanceof BaseRailBlock rail) || !state.is(BlockTags.RAILS)) return original;
        if (RailwayCouplings.heldOnTrack(cart, level)) return 0;
        if (cart.isInWater()) return original;
        var shape = rail.getRailDirection(state, level, track, cart);
        BlockPos first;
        BlockPos second;
        // A ridden follower only moves at 75% of its set velocity in vanilla.
        double cap = RailwayCouplings.clearance(cart, level);
        if (RailwayCouplings.towing(cart, level)) cap = Math.min(cap, 0.36);
        if (shape == RailShape.EAST_WEST) {
            first = track.east();
            second = track.west();
        } else if (shape == RailShape.NORTH_SOUTH) {
            first = track.north();
            second = track.south();
        } else {
            return Math.min(original, cap);
        }
        if (!tldb$straightRail(level, cart, first, shape) || !tldb$straightRail(level, cart, second, shape)) {
            return Math.min(original, cap);
        }
        return Math.min(cap, Math.max(original, cart instanceof MinecartFurnace ? 0.50 : 0.70));
    }

    private static boolean tldb$straightRail(ServerLevel level, AbstractMinecart cart, BlockPos pos, RailShape shape) {
        if (!level.hasChunkAt(pos)) return false;
        var state = level.getBlockState(pos);
        return state.is(BlockTags.RAILS) && state.getBlock() instanceof BaseRailBlock rail
                && rail.getRailDirection(state, level, pos, cart) == shape;
    }
}
