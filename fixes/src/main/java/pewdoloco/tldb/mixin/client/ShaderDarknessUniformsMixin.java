package pewdoloco.tldb.mixin.client;

import net.irisshaders.iris.gl.uniform.FloatSupplier;
import net.irisshaders.iris.gl.uniform.UniformHolder;
import net.irisshaders.iris.gl.uniform.UniformUpdateFrequency;
import net.irisshaders.iris.shaderpack.IdMap;
import net.irisshaders.iris.shaderpack.properties.PackDirectives;
import net.irisshaders.iris.uniforms.FrameUpdateNotifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.client.ShaderDarknessBridge;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.CommonUniforms", remap = false)
public abstract class ShaderDarknessUniformsMixin {
    @Inject(method = "addNonDynamicUniforms", at = @At("RETURN"))
    private static void tldb$uniforms(UniformHolder holder, IdMap ids, PackDirectives directives,
                                     FrameUpdateNotifier notifier, CallbackInfo ci) {
        holder.uniform1f(UniformUpdateFrequency.PER_FRAME, "tldbDarknessActive", (FloatSupplier) ShaderDarknessBridge::active);
        for (int sky = 0; sky < 16; sky++) {
            final int row = sky;
            holder.uniformMatrixFromArray(UniformUpdateFrequency.PER_FRAME, "tldbLight" + sky,
                    () -> ShaderDarknessBridge.row(row));
        }
    }
}
