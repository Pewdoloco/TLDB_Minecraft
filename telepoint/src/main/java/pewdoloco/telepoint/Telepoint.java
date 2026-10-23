package pewdoloco.telepoint;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(Telepoint.MOD_ID)
public final class Telepoint {
    public static final String MOD_ID = "telepoint";

    public Telepoint(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> TelepointCommand.register(e.getDispatcher()));
    }
}
