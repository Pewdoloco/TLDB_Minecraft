package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pt.gif.cave_dweller.config.ModConfiguration;
import pt.gif.cave_dweller.util.Utils;

import java.util.Optional;

/**
 * Предохранитель появления Cave Dweller: «жертва» мода запоминается и может пережить смерть и возрождение игрока —
 * тогда он появлялся на поверхности рядом с кроватью. Перед любым появлением цель должна быть живой, не устаревшей копией
 * игрока, в том же мире, глубже spawnHeight и не на поверхности (если поверхность запрещена) — иначе появления нет.
 */
@Mixin(value = Utils.class, remap = false)
public abstract class CaveDwellerSpawnGuardMixin {
    @Inject(method = "trySpawnMob", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$guard(Entity target, EntityType<?> type, MobSpawnType spawnType, ServerLevel level, BlockPos center,
                                   int attempts, int range, int yRange, SpawnUtil.Strategy strategy,
                                   CallbackInfoReturnable<Optional<? extends Mob>> cir) {
        boolean ok = target != null && target.isAlive() && !target.isRemoved() && target.level() == level
                && target.getY() < ModConfiguration.SERVER.getSpawnHeight()
                && (ModConfiguration.SERVER.allowSurfaceSpawn() || !Utils.isOnSurface(target));
        if (!ok) cir.setReturnValue(Optional.empty());
    }
}
