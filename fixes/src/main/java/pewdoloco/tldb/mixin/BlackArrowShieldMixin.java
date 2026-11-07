package pewdoloco.tldb.mixin;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.BardBow;

/** Щит не держит чёрную стрелу; поднятый щит при этом хрустит. */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class BlackArrowShieldMixin {
    @Inject(method = "isDamageSourceBlocked", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$pierce(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        Entity direct = source.getDirectEntity();
        if (direct == null || !direct.getTags().contains(BardBow.TAG)) return;
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.isBlocking() && !self.level().isClientSide)
            self.level().playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 1.0F, 0.7F);
        cir.setReturnValue(false);
    }
}
