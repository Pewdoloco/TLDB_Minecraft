package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pt.gif.cave_dweller.util.Utils;

import java.util.Optional;

/**
 * Отладка (тег tldb.dw_watch): каждая попытка мода создать Cave Dweller — в чат, с разбором, на какой проверке
 * отсеялись его случайные точки: нет места (порода/нет пола), светло, другие правила появления, игрок ближе 16 блоков,
 * нет пути до игрока. Только считает — поведение мода не меняет.
 */
@Mixin(value = Utils.class, remap = false)
public abstract class CaveDwellerSpawnReportMixin {
    @Unique private static int tldb$noPlace, tldb$lit, tldb$rules, tldb$tooClose, tldb$noPath;

    @Inject(method = "trySpawnMob", at = @At("HEAD"), remap = false)
    private static void tldb$reset(Entity target, EntityType<?> type, MobSpawnType spawnType, ServerLevel level, BlockPos center,
                                   int attempts, int range, int yRange, SpawnUtil.Strategy strategy,
                                   CallbackInfoReturnable<Optional<? extends Mob>> cir) {
        tldb$noPlace = tldb$lit = tldb$rules = tldb$tooClose = tldb$noPath = 0;
    }

    @WrapOperation(method = "trySpawnMob", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lpt/gif/cave_dweller/util/Utils;moveToPossibleSpawnPosition(Lnet/minecraft/server/level/ServerLevel;ILnet/minecraft/core/BlockPos$MutableBlockPos;Lnet/minecraft/util/SpawnUtil$Strategy;)Z"))
    private static boolean tldb$place(ServerLevel level, int yRange, BlockPos.MutableBlockPos pos, SpawnUtil.Strategy strategy, Operation<Boolean> op) {
        boolean ok = op.call(level, yRange, pos, strategy);
        if (!ok) tldb$noPlace++;
        return ok;
    }

    @WrapOperation(method = "trySpawnMob", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/neoforged/neoforge/event/EventHooks;checkSpawnPosition(Lnet/minecraft/world/entity/Mob;Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/entity/MobSpawnType;)Z"))
    private static boolean tldb$rulesCheck(Mob mob, ServerLevelAccessor level, MobSpawnType type, Operation<Boolean> op) {
        boolean ok = op.call(mob, level, type);
        if (!ok) {
            if (mob.level().getBrightness(LightLayer.BLOCK, mob.blockPosition()) > 0) tldb$lit++;
            else tldb$rules++;
        }
        return ok;
    }

    @WrapOperation(method = "trySpawnMob", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/level/Level;getNearestPlayer(Lnet/minecraft/world/entity/Entity;D)Lnet/minecraft/world/entity/player/Player;"))
    private static Player tldb$close(Level level, Entity e, double dist, Operation<Player> op) {
        Player p = op.call(level, e, dist);
        if (p != null) tldb$tooClose++;
        return p;
    }

    @WrapOperation(method = "trySpawnMob", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/level/pathfinder/Path;canReach()Z"))
    private static boolean tldb$path(Path path, Operation<Boolean> op) {
        boolean ok = op.call(path);
        if (!ok) tldb$noPath++;
        return ok;
    }

    @Inject(method = "trySpawnMob", at = @At("RETURN"), remap = false)
    private static void tldb$report(Entity target, EntityType<?> type, MobSpawnType spawnType, ServerLevel level, BlockPos center,
                                    int attempts, int range, int yRange, SpawnUtil.Strategy strategy,
                                    CallbackInfoReturnable<Optional<? extends Mob>> cir) {
        if (!"cave_dweller".equals(BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace())) return;
        Optional<? extends Mob> result = cir.getReturnValue();
        Component msg;
        if (result.isPresent()) {
            Mob m = result.get();
            msg = Component.literal(String.format("[Cave Dweller] появился: %d %d %d, %.0f блоков от тебя",
                    m.getBlockX(), m.getBlockY(), m.getBlockZ(), m.distanceTo(target))).withStyle(ChatFormatting.GOLD);
        } else {
            msg = Component.literal(String.format(
                    "[Cave Dweller] не появился. Из %d случайных точек (±%d по горизонтали, ±%d по высоте): нет места (порода/нет пола) %d, светло %d, другие правила появления %d, игрок ближе 16 блоков %d, нет пути до тебя %d",
                    attempts, range, yRange, tldb$noPlace, tldb$lit, tldb$rules, tldb$tooClose, tldb$noPath)).withStyle(ChatFormatting.YELLOW);
        }
        for (ServerPlayer p : level.players()) if (p.getTags().contains("tldb.dw_watch")) p.sendSystemMessage(msg);
    }
}
