package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.SkeletonSquadsWatch;

@Mixin(value = LivingEntity.class, remap = false)
public abstract class SkeletonArenaDamageMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void tldb$protectFromArenaSkeletons(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer && source.getEntity() instanceof AbstractSkeleton skeleton
                && skeleton.getTags().contains("tldb.test11") && skeleton.getTags().contains(SkeletonSquadsWatch.SQUAD)) {
            cir.setReturnValue(false);
        }
    }
}
