package pewdoloco.tldb;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.HandlerThread;

@Mod(TldbFixes.MOD_ID)
public final class TldbFixes {
    public static final String MOD_ID = "tldb_fixes";

    public TldbFixes(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, TldbSettings.SPEC, "tldb-server.toml");
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT)
            container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, TldbClientSettings.SPEC, "tldb-client.toml");
        modBus.addListener(this::registerPayloads);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().executesOn(HandlerThread.MAIN)
                .playToServer(RailwayControlPayload.TYPE, RailwayControlPayload.CODEC, RailwayControlPayload::handle)
                .playToClient(VisualSessionPayload.TYPE, VisualSessionPayload.CODEC, VisualSessionPayload::handle);
    }
}
