package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mcjty.incontrol.data.DataStorage;
import mcjty.incontrol.mob.DefaultMob;
import mcjty.incontrol.spawner.SpawnerRule;
import mcjty.incontrol.spawner.SpawnerSystem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.GameplayModules;
import pewdoloco.tldb.SkeletonSquadsWatch;

@Mixin(value = SpawnerSystem.class, remap = false)
public abstract class InControlSkeletonSquadMixin {
    private static final String SPAWN = "executeRule(ILmcjty/incontrol/spawner/SpawnerRule;"
            + "Lnet/minecraft/server/level/ServerLevel;Lmcjty/incontrol/mob/DefaultMob;"
            + "Lnet/minecraft/world/entity/MobCategory;F)V";

    @Inject(method = "executeRule(ILmcjty/incontrol/spawner/SpawnerRule;Lnet/minecraft/world/level/Level;Lmcjty/incontrol/data/DataStorage;)V",
            at = @At("HEAD"), cancellable = true)
    private static void tldb$disableSquadSpawn(int index, SpawnerRule rule, Level world, DataStorage data, CallbackInfo ci) {
        if (world instanceof ServerLevel level && rule.getScoreboardTags().contains(SkeletonSquadsWatch.SQUAD)
                && !GameplayModules.enabled(level, "#skeleton_volley")) {
            ci.cancel();
        }
    }

    @WrapOperation(method = SPAWN, at = @At(value = "INVOKE",
            target = "Lmcjty/incontrol/spawner/SpawnerRule;getPersecond()F"))
    private static float tldb$fastSkeletons(SpawnerRule rule, Operation<Float> original, int index,
                                           SpawnerRule enclosingRule, ServerLevel level) {
        return rule.getScoreboardTags().contains(SkeletonSquadsWatch.SQUAD) && SkeletonSquadsWatch.fast(level)
                ? 1.0f : original.call(rule);
    }

    @WrapOperation(method = SPAWN, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)V"))
    private static void tldb$reportSkeletonSpawn(ServerLevel level, Entity entity, Operation<Void> original,
                                                 int index, SpawnerRule rule) {
        original.call(level, entity);
        if (rule.getScoreboardTags().contains(SkeletonSquadsWatch.SQUAD)) {
            SkeletonSquadsWatch.spawned(level, entity);
        }
    }
}
