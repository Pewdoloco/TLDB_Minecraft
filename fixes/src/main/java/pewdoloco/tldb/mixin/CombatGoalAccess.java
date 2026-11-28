package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read-only access for the opt-in development observer. */
@Mixin(value = Mob.class, remap = false)
public interface CombatGoalAccess {
    @Accessor("goalSelector") GoalSelector tldb$combatGoals();
    @Accessor("targetSelector") GoalSelector tldb$combatTargets();
}
