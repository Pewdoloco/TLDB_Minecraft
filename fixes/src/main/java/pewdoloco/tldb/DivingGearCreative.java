package pewdoloco.tldb;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraft.world.item.CreativeModeTab;

import java.util.ArrayList;

@EventBusSubscriber(modid = TldbFixes.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class DivingGearCreative {
    @SubscribeEvent
    public static void contents(BuildCreativeModeTabContentsEvent event) {
        // NeoForge exposes read-only views; mutate through the event API, from snapshots.
        for (var stack : new ArrayList<>(event.getParentEntries())) {
            if (DivingGear.blocked(stack)) event.remove(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
        for (var stack : new ArrayList<>(event.getSearchEntries())) {
            if (DivingGear.blocked(stack)) event.remove(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
        }
    }
}
