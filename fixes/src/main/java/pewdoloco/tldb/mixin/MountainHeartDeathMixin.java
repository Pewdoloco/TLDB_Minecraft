package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.MountainHeart;

/**
 * «Сердце горы»: смерть, которую никто не отменил (Hardcore Revival уже решил — не в нокаут), на последнем сердце
 * отменяется, если Сердце в инвентаре.
 */
@Mixin(value = CommonHooks.class, remap = false)
public abstract class MountainHeartDeathMixin {
    @Inject(method = "onLivingDeath", at = @At("RETURN"), cancellable = true, remap = false)
    private static void tldb$mountainHeart(LivingEntity entity, DamageSource src, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && entity instanceof ServerPlayer p && MountainHeart.trySave(p, src)) cir.setReturnValue(true);
    }
}
