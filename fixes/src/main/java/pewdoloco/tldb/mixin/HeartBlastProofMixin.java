package pewdoloco.tldb.mixin;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.MountainHeart;

/** Сердце горы на земле взрывом не уничтожается (детонация скоплений — HeartDetonation — их разбрасывает). */
@Mixin(value = ItemEntity.class, remap = false)
public abstract class HeartBlastProofMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$heartBlastProof(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.is(DamageTypeTags.IS_EXPLOSION) && MountainHeart.is(((ItemEntity) (Object) this).getItem())) cir.setReturnValue(false);
    }
}
