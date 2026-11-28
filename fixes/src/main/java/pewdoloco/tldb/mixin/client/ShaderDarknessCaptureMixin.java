package pewdoloco.tldb.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.client.ShaderDarknessBridge;

@Pseudo
@Mixin(targets = "com.payangar.moredarkness.darkness.DarknessCalculator", remap = false)
public abstract class ShaderDarknessCaptureMixin {
    @Inject(method = "darken", at = @At("RETURN"))
    private static void tldb$capture(int color, int block, int sky, CallbackInfoReturnable<Integer> cir) {
        ShaderDarknessBridge.capture(color, cir.getReturnValue(), block, sky);
    }
}
