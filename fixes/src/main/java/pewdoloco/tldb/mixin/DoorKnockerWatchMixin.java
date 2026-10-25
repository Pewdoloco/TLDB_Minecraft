package pewdoloco.tldb.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.UUID;

/**
 * Наблюдение за Door Knocker (/function tldb:debug/door_watch — тег tldb.dk_watch), по образцу dweller_watch:
 * раз в секунду строка над хотбаром — через сколько стук в дверь и в люк; таймеры проматываются до 5 с,
 * чтобы попытки шли часто. Итог каждой попытки — в чат (DoorKnockerManagerMixin, DoorKnockerSearchWatchMixin).
 */
@Mixin(targets = "com.apelsinpro2009.doorknocker.DoorKnockerManager", remap = false)
public abstract class DoorKnockerWatchMixin {
    @Shadow(remap = false) @Final private static Map<UUID, Integer> TIMERS;
    @Shadow(remap = false) @Final private static Map<UUID, Integer> TRAP_TIMERS;
    @Shadow(remap = false) private static MinecraftServer activeServer;

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private static void tldb$watch(ServerTickEvent.Post event, CallbackInfo ci) {
        MinecraftServer server = activeServer;
        if (server == null || server.getTickCount() % 20 != 0) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!p.getTags().contains("tldb.dk_watch")) continue;
            UUID id = p.getUUID();
            for (Map<UUID, Integer> m : java.util.List.of(TIMERS, TRAP_TIMERS)) {
                Integer t = m.get(id);
                if (t != null && t > 100) m.put(id, 100);
            }
            Integer door = TIMERS.get(id), trap = TRAP_TIMERS.get(id);
            p.displayClientMessage(Component.literal("Стук: дверь через ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(door == null ? "—" : (door / 20) + " с").withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" · люк через ").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(trap == null ? "—" : (trap / 20) + " с").withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" · " + (p.level().isNight() ? "ночь: двери до 48 бл." : "день: двери до 32 бл.")
                            + (p.isSpectator() ? " · наблюдателю не стучат" : "")).withStyle(ChatFormatting.GRAY)), true);
        }
    }
}
