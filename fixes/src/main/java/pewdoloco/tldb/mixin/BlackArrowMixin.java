package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.BardBow;

/** Чёрная стрела в полёте и при попадании: дым, цела или сломалась. */
@Mixin(value = AbstractArrow.class, remap = false)
public abstract class BlackArrowMixin {
    @Shadow(remap = false) protected boolean inGround;

    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private void tldb$trail(CallbackInfo ci) {
        BardBow.trail((AbstractArrow) (Object) this, inGround);
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"), remap = false)
    private void tldb$rollEntity(EntityHitResult hit, CallbackInfo ci) {
        BardBow.roll((AbstractArrow) (Object) this);
    }

    @Inject(method = "onHitEntity", at = @At("TAIL"), remap = false)
    private void tldb$afterEntity(EntityHitResult hit, CallbackInfo ci) {
        BardBow.afterHitEntity((AbstractArrow) (Object) this);
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"), remap = false)
    private void tldb$rollBlock(BlockHitResult hit, CallbackInfo ci) {
        BardBow.roll((AbstractArrow) (Object) this);
    }

    @Inject(method = "onHitBlock", at = @At("TAIL"), remap = false)
    private void tldb$afterBlock(BlockHitResult hit, CallbackInfo ci) {
        BardBow.afterHitBlock((AbstractArrow) (Object) this);
    }
}
