package pewdoloco.tldb;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.vehicle.Minecart;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The server derives both the action and the engine from the sender's current state. */
public record RailwayControlPayload() implements CustomPacketPayload {
    public static final RailwayControlPayload INSTANCE = new RailwayControlPayload();
    public static final Type<RailwayControlPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TldbFixes.MOD_ID, "railway_control"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RailwayControlPayload> CODEC = StreamCodec.unit(INSTANCE);
    private static final Map<ServerPlayer, Integer> nextInput = new WeakHashMap<>();

    @Override
    public Type<RailwayControlPayload> type() {
        return TYPE;
    }

    static void handle(RailwayControlPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.isSpectator()
                || !player.isAlive() || !(player.getVehicle() instanceof Minecart seat)) return;

        var level = player.serverLevel();
        int tick = level.getServer().getTickCount();
        if (tick < nextInput.getOrDefault(player, tick)) return;
        nextInput.put(player, tick + 5);

        if (!GameplayModules.enabled(level, "#railway") || !RailwayCouplings.controlsEnabled(level)) {
            RailwayNotices.coupling(player, Component.literal("Управление локомотивом отключено на сервере."));
            return;
        }
        var engine = RailwayCouplings.passengerEngine(player, seat);
        if (engine == null) return;

        var locomotive = (RailwayLocomotive) engine;
        var held = player.getMainHandItem();
        if (RailwayLocomotive.isFuel(held)) {
            locomotive.railwayRefuel(player, held);
        } else if (held.isEmpty()) {
            locomotive.railwayToggleBrake(player);
        } else if (RailwayArmor.handles(held)) {
            RailwayArmor.interact(engine, player, held);
        } else {
            RailwayNotices.coupling(player, Component.literal(
                    "Пустая рука · тормоз. Уголь · заправка. Блок железа или ножницы · броня."));
        }
    }
}
