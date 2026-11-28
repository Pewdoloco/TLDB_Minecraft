package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import insane96mcp.enhancedai.ai.EAIRangedAttackGoal;
import insane96mcp.enhancedai.module.skeleton.shoot.EAIRangedBowAttackGoal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.GameplayModules;

@Mixin(value = EAIRangedBowAttackGoal.class, remap = false)
public abstract class SkeletonVolleyMixin extends EAIRangedAttackGoal<AbstractSkeleton> {
    private SkeletonVolleyMixin() {
        super(null, 0, null, null, null, null);
    }

    @ModifyExpressionValue(method = "attackTick", at = @At(value = "INVOKE",
            target = "Linsane96mcp/enhancedai/module/skeleton/shoot/EAIRangedBowAttackGoal;getBowChargeTicks(Lnet/minecraft/world/entity/LivingEntity;)I"))
    private int tldb$holdForVolley(int charge, LivingEntity target, double distanceSquared, boolean visible) {
        if (!mob.getTags().contains("tldb.skeleton_squad") || !(mob.level() instanceof ServerLevel level)
                || !GameplayModules.enabled(level, "#skeleton_volley") || level.getGameTime() % 60 < 4) {
            return charge;
        }
        // Keep the normal Enhanced AI shot when the squad has scattered or lost line of sight.
        boolean hasAlly = !level.getEntitiesOfClass(AbstractSkeleton.class, mob.getBoundingBox().inflate(8.0),
                ally -> ally != mob && ally.isAlive() && ally.getTarget() == target
                        && ally.getTags().contains("tldb.skeleton_squad") && ally.getSensing().hasLineOfSight(target)).isEmpty();
        return hasAlly ? Integer.MAX_VALUE : charge;
    }
}
