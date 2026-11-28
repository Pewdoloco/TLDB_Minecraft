package pewdoloco.tldb;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;

public final class RailwayNotices {
    public static final String FUEL = "tldb.railway.fuel_notice";
    public static final String COUPLING = "tldb.railway.coupling_notice";

    private RailwayNotices() {}

    public static void fuel(ServerPlayer player, String state, String remaining, boolean armored) {
        String name = armored ? "Бронелокомотив" : "Локомотив";
        send(player, Component.translatableWithFallback(FUEL, name + " · %s · топливо %s", state, remaining));
    }

    public static void coupling(ServerPlayer player, Component text) {
        send(player, Component.translatableWithFallback(COUPLING, "%s", text));
    }

    private static void send(ServerPlayer player, Component message) {
        player.connection.send(new ClientboundSetActionBarTextPacket(message));
    }
}
