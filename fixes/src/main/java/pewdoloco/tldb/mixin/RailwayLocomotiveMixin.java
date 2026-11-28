package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.GameplayModules;
import pewdoloco.tldb.RailwayArmor;
import pewdoloco.tldb.RailwayCouplings;
import pewdoloco.tldb.RailwayLocomotive;
import pewdoloco.tldb.RailwayNotices;

@Mixin(value = MinecartFurnace.class, remap = false)
public abstract class RailwayLocomotiveMixin implements RailwayLocomotive {
    @Unique private static final EntityDataAccessor<Boolean> TLDB_ARMOR_VISIBLE =
            SynchedEntityData.defineId(MinecartFurnace.class, EntityDataSerializers.BOOLEAN);
    @Shadow private int fuel;
    @Shadow public double xPush;
    @Shadow public double zPush;
    @Unique private boolean tldb$parked = true;
    @Unique private boolean tldb$warnedLowFuel;
    @Unique private final Set<UUID> tldb$lastRiders = new HashSet<>();
    @Unique private String tldb$lastStatus;

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void tldb$defineArmor(SynchedEntityData.Builder data, CallbackInfo ci) {
        data.define(TLDB_ARMOR_VISIBLE, false);
    }

    @Override
    public boolean railwayArmorVisible() {
        return ((MinecartFurnace) (Object) this).getEntityData().get(TLDB_ARMOR_VISIBLE);
    }

    @Override
    public void railwaySetArmorVisible(boolean visible) {
        ((MinecartFurnace) (Object) this).getEntityData().set(TLDB_ARMOR_VISIBLE, visible);
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void tldb$locomotiveControls(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!(player instanceof ServerPlayer serverPlayer) || player.isSpectator()
                || !GameplayModules.enabled(serverPlayer.serverLevel(), "#railway")) return;
        ItemStack used = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND && used.isEmpty()) {
            railwayShowStatus(serverPlayer);
            cir.setReturnValue(InteractionResult.CONSUME);
            return;
        }
        if (!RailwayCouplings.controlsEnabled(serverPlayer.serverLevel())) return;
        if (hand == InteractionHand.MAIN_HAND && used.isEmpty() && !player.isShiftKeyDown()) {
            used = player.getOffhandItem();
            if (!RailwayLocomotive.isFuel(used)) used = ItemStack.EMPTY;
        }
        if (RailwayLocomotive.isFuel(used)) {
            railwayRefuel(serverPlayer, used);
            cir.setReturnValue(InteractionResult.CONSUME);
        } else if (hand == InteractionHand.MAIN_HAND && used.isEmpty()) {
            railwayToggleBrake(serverPlayer);
            cir.setReturnValue(InteractionResult.CONSUME);
        } else {
            // Preserve ordinary item use without letting an unrelated click redirect the furnace.
            cir.setReturnValue(InteractionResult.PASS);
        }
    }

    @Inject(method = "interact", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/vehicle/MinecartFurnace;fuel:I", opcode = Opcodes.PUTFIELD,
            shift = At.Shift.AFTER))
    private void tldb$showVanillaRefueling(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (player instanceof ServerPlayer serverPlayer && GameplayModules.enabled(serverPlayer.serverLevel(), "#railway")) {
            var engine = (MinecartFurnace) (Object) this;
            tldb$showFuel(serverPlayer, tldb$state(engine, serverPlayer.serverLevel()));
        }
    }

    @Override
    public void railwayRefuel(ServerPlayer player, ItemStack used) {
        if (fuel <= 32000 - 3600) {
            used.consume(1, player);
            fuel += 3600;
            tldb$warnedLowFuel = false;
            railwayShowStatus(player);
        } else {
            tldb$showFuel(player, "уголь не помещается");
        }
    }

    @Override
    public void railwayToggleBrake(ServerPlayer player) {
        var engine = (MinecartFurnace) (Object) this;
        ServerLevel level = player.serverLevel();
        if (!tldb$parked) {
            railwayApplyBrake();
        } else {
            if (fuel <= 0) {
                tldb$showFuel(player, "нет топлива");
                return;
            }
            if (!RailwayCouplings.trainLoaded(engine, level)) {
                tldb$showFuel(player, "состав ещё не загружен");
                return;
            }
            var direction = RailwayCouplings.departureDirection(engine, player, level);
            if (direction == null) {
                tldb$showFuel(player, "нет свободного направления по рельсам");
                return;
            }
            xPush = direction.getStepX();
            zPush = direction.getStepZ();
            tldb$parked = false;
            if (!RailwayCouplings.brakingRail(level, engine.getCurrentRailPosition())) {
                engine.setDeltaMovement(xPush * 0.08, 0, zPush * 0.08);
            }
        }
        railwayShowStatus(player);
    }

    @Override
    public boolean railwayParked() {
        return tldb$parked;
    }

    @Override
    public Vec3 railwayThrust() {
        return fuel > 0 ? new Vec3(xPush, 0, zPush) : Vec3.ZERO;
    }

    @Override
    public void railwayApplyBrake() {
        tldb$parked = true;
        xPush = 0;
        zPush = 0;
        RailwayCouplings.stopHorizontal((MinecartFurnace) (Object) this);
    }

    @Override
    public void railwayShowStatus(ServerPlayer player) {
        tldb$showFuel(player, tldb$state((MinecartFurnace) (Object) this, player.serverLevel()));
    }

    @Unique
    private String tldb$state(MinecartFurnace engine, ServerLevel level) {
        if (!RailwayCouplings.onTrack(level, engine.getCurrentRailPosition())) return "вне рельсов";
        if (tldb$parked && RailwayCouplings.controlsEnabled(level)) return "стояночный тормоз";
        if (RailwayCouplings.brakingRail(level, engine.getCurrentRailPosition())) return "ждёт сигнала станции";
        if (!RailwayCouplings.trainLoaded(engine, level)) return "состав ещё не загружен";
        if (RailwayCouplings.blockedByTightTurn(engine, level)) return "тесный поворот";
        if (fuel <= 0) return "нет топлива";
        if (RailwayCouplings.trainStrained(engine, level)) return "сцепка натянута · проверь путь между вагонами";
        if (engine.horizontalCollision) return "препятствие";
        if (engine.getDeltaMovement().horizontalDistanceSqr() >= 0.0025) return "на ходу";
        return "готов к движению";
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/vehicle/MinecartFurnace;fuel:I",
            opcode = Opcodes.GETFIELD, ordinal = 0))
    private int tldb$saveFuelWhenHeld(int available) {
        var engine = (MinecartFurnace) (Object) this;
        if (engine.level() instanceof ServerLevel level && GameplayModules.enabled(level, "#railway")
                && RailwayCouplings.controlsEnabled(level) && RailwayCouplings.holding(engine, level)) {
            // Skip the decrement; the remaining reads still see the real fuel.
            return 0;
        }
        return available;
    }

    @Unique
    private void tldb$showFuel(ServerPlayer player, String state) {
        int seconds = Math.max(0, (fuel + 19) / 20);
        String remaining = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
        RailwayNotices.fuel(player, state, remaining, RailwayArmor.installed((MinecartFurnace) (Object) this));
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tldb$syncArmor(CallbackInfo ci) {
        var engine = (MinecartFurnace) (Object) this;
        if (engine.level() instanceof ServerLevel) {
            // Populate the tracked value for carts saved before the armor was visible.
            railwaySetArmorVisible(RailwayArmor.installed(engine));
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void tldb$updateTrain(CallbackInfo ci) {
        var engine = (MinecartFurnace) (Object) this;
        if (!(engine.level() instanceof ServerLevel level) || !GameplayModules.enabled(level, "#railway")) return;
        if (RailwayCouplings.holding(engine, level) && RailwayCouplings.onTrack(level, engine.getCurrentRailPosition())) {
            RailwayCouplings.stopHorizontal(engine);
        }
        if (level.getGameTime() % 10 != 0 || !RailwayCouplings.controlsEnabled(level)) return;
        var riders = RailwayCouplings.riders(engine, level);
        boolean lowFuel = fuel > 0 && fuel <= 600;
        String state = tldb$state(engine, level);
        boolean stopped = !state.equals("на ходу") && !state.equals("готов к движению");
        for (ServerPlayer rider : riders) {
            if (lowFuel && !tldb$warnedLowFuel && !stopped) {
                tldb$showFuel(rider, "мало топлива");
            } else if (!tldb$lastRiders.contains(rider.getUUID()) || (stopped && !state.equals(tldb$lastStatus))) {
                tldb$showFuel(rider, state);
            }
        }
        tldb$lastStatus = state;
        tldb$lastRiders.clear();
        for (ServerPlayer rider : riders) tldb$lastRiders.add(rider.getUUID());
        tldb$warnedLowFuel = lowFuel;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void tldb$writeBrake(CompoundTag tag, CallbackInfo ci) {
        tag.putBoolean("TldbRailwayParked", tldb$parked);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void tldb$readBrake(CompoundTag tag, CallbackInfo ci) {
        // Powered legacy carts retain their departure state; a new empty cart starts parked.
        tldb$parked = tag.contains("TldbRailwayParked") ? tag.getBoolean("TldbRailwayParked")
                : fuel <= 0 || xPush * xPush + zPush * zPush < 1.0e-7;
    }
}
