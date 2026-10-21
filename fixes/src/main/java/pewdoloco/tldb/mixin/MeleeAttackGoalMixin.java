package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.MeleeReach;

/** Мобы не бьют сквозь закрытые люки, стекло и стены (окно двери и прутья — можно). */
@Mixin(value = MeleeAttackGoal.class, remap = false)
public abstract class MeleeAttackGoalMixin {
    @Shadow @Final protected PathfinderMob mob;

    @ModifyReturnValue(method = "canPerformAttack", at = @At("RETURN"), remap = false)
    private boolean tldb$needClearReach(boolean canAttack, @Local(argsOnly = true) LivingEntity target) {
        return canAttack && MeleeReach.clear(this.mob, target);
    }
}
