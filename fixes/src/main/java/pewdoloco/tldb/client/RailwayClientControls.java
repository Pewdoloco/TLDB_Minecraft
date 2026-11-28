package pewdoloco.tldb.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.vehicle.Minecart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import pewdoloco.tldb.RailwayControlPayload;
import pewdoloco.tldb.TldbFixes;

@EventBusSubscriber(modid = TldbFixes.MOD_ID, value = Dist.CLIENT)
public final class RailwayClientControls {
    private static final KeyMapping CONTROL = new KeyMapping(
            "key.tldb_fixes.railway_control", InputConstants.KEY_J, "key.categories.tldb_fixes");

    private RailwayClientControls() {}

    @SubscribeEvent
    public static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(CONTROL);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (!CONTROL.consumeClick()) return;
        while (CONTROL.consumeClick()) {
            // One request per client tick, even if the window resumes after several clicks.
        }
        var game = Minecraft.getInstance();
        var player = game.player;
        if (game.screen != null || player == null || !(player.getVehicle() instanceof Minecart)) return;

        if (player.connection.hasChannel(RailwayControlPayload.TYPE)) {
            PacketDistributor.sendToServer(RailwayControlPayload.INSTANCE);
        } else {
            player.displayClientMessage(Component.translatable("key.tldb_fixes.railway_control.unavailable"), true);
        }
    }
}
