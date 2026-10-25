package pewdoloco.tldb.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pt.gif.cave_dweller.CaveDweller;
import pt.gif.cave_dweller.config.ModConfiguration;
import pt.gif.cave_dweller.config.ServerConfig;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;
import pt.gif.cave_dweller.util.Utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Отладка появления Cave Dweller (/function tldb:debug/dweller_watch — тег tldb.dw_watch на игроке).
 * Раз в секунду: строка над хотбаром — таймер, считает ли мод игрока «жертвой» (его собственная проверка
 * isRelevantPlayer) и почему нет, сколько Cave Dweller в мире. Таймер сам проматывается до конца (паузы тоже),
 * когда условия выполнены. Попытки появления сообщает CaveDwellerSpawnReportMixin.
 */
@Mixin(value = CaveDweller.class, remap = false)
public abstract class CaveDwellerWatchMixin {
    @Shadow(remap = false)
    private boolean isRelevantPlayer(ServerPlayer player) {
        throw new AssertionError();
    }

    @Inject(method = "handleLogic", at = @At("HEAD"), remap = false)
    private void tldb$watch(ServerLevel level, CallbackInfo ci) {
        if (level.getGameTime() % 20 != 0) return;
        List<ServerPlayer> watchers = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (p.getTags().contains("tldb.dw_watch")) watchers.add(p);
        if (watchers.isEmpty()) return;

        ServerConfig cfg = ModConfiguration.SERVER;
        ResourceLocation dim = level.dimension().location();
        Pair<Integer, Integer> timer = null;
        try {
            timer = CaveDweller.getTimer(dim, "spawn");
        } catch (RuntimeException ignored) {
        }
        int dwellers = 0;
        for (Entity e : level.getAllEntities()) if (e instanceof CaveDwellerEntity && e.isAlive()) dwellers++;

        boolean anyVictim = false;
        for (ServerPlayer p : watchers) {
            boolean victim = isRelevantPlayer(p);
            anyVictim |= victim;
            MutableComponent msg = Component.literal("Таймер ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(timer == null ? "—" : String.format("%.0f/%.0f с", timer.getFirst() / 20.0, timer.getSecond() / 20.0)).withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" · жертва: ").withStyle(ChatFormatting.GRAY))
                    .append(victim ? Component.literal("ДА").withStyle(ChatFormatting.GREEN)
                            : Component.literal("НЕТ — " + tldb$why(p, level, cfg)).withStyle(ChatFormatting.RED))
                    .append(Component.literal(" · Cave Dweller " + dwellers + "/" + cfg.getMaxAmountAllowed()).withStyle(ChatFormatting.GRAY));
            p.displayClientMessage(msg, true);
        }
        // Проматываем до конца, только пока условия выполнены (таймер мода и так идёт лишь при наличии «жертвы»).
        if (anyVictim && timer != null && timer.getFirst() < timer.getSecond()) {
            CaveDweller.speedUpTimers(dim, timer.getSecond() - timer.getFirst() + 1, 0);
        }
    }

    @Unique
    private static String tldb$why(ServerPlayer p, ServerLevel level, ServerConfig cfg) {
        List<String> r = new ArrayList<>();
        if (!Utils.isValidTarget(p)) r.add("творческий/наблюдатель/невидим");
        if (p.getY() >= cfg.getSpawnHeight()) r.add("выше Y " + cfg.getSpawnHeight());
        if (!cfg.allowSurfaceSpawn() && Utils.isOnSurface(p)) r.add("мод считает это поверхностью");
        BlockPos pos = p.blockPosition();
        int sky = level.getBrightness(LightLayer.SKY, pos);
        if (sky >= cfg.getSpawnSkyLightLevel()) r.add("свет неба " + sky);
        int block = level.getBrightness(LightLayer.BLOCK, pos);
        if (block > cfg.getSpawnBlockLightLevel()) r.add("свет блоков " + block);
        return r.isEmpty() ? "другие условия мода (измерение/биом)" : String.join(", ", r);
    }
}
