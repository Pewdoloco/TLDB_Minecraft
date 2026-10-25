package pewdoloco.tldb.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pt.gif.cave_dweller.util.Utils;

import java.util.Optional;

/** Отладка (тег tldb.dw_watch): каждая попытка мода создать Cave Dweller — в чат, удалась или нет. */
@Mixin(value = Utils.class, remap = false)
public abstract class CaveDwellerSpawnReportMixin {
    @Inject(method = "trySpawnMob", at = @At("RETURN"), remap = false)
    private static void tldb$report(Entity target, EntityType<?> type, MobSpawnType spawnType, ServerLevel level, BlockPos center,
                                    int attempts, int range, int yRange, SpawnUtil.Strategy strategy,
                                    CallbackInfoReturnable<Optional<? extends Mob>> cir) {
        if (!"cave_dweller".equals(BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace())) return;
        Optional<? extends Mob> result = cir.getReturnValue();
        for (ServerPlayer p : level.players()) {
            if (!p.getTags().contains("tldb.dw_watch")) continue;
            if (result.isPresent()) {
                Mob m = result.get();
                p.sendSystemMessage(Component.literal(String.format("[Cave Dweller] появился: %d %d %d, %.0f блоков от тебя",
                        m.getBlockX(), m.getBlockY(), m.getBlockZ(), m.distanceTo(p))).withStyle(ChatFormatting.GOLD));
            } else {
                p.sendSystemMessage(Component.literal("[Cave Dweller] попытка появления не удалась: в " + range
                        + " блоках не нашлось тёмного места" + " с проходом к тебе").withStyle(ChatFormatting.YELLOW));
            }
        }
    }
}
