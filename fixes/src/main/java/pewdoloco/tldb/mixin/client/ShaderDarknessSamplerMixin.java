package pewdoloco.tldb.mixin.client;

import net.irisshaders.iris.gl.sampler.SamplerHolder;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.client.ShaderDarknessBridge;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.samplers.IrisSamplers", remap = false)
public abstract class ShaderDarknessSamplerMixin {
    @Inject(method = "addLevelSamplers", at = @At("RETURN"))
    private static void tldb$lightmap(SamplerHolder holder, WorldRenderingPipeline pipeline, AbstractTexture texture,
                                      boolean a, boolean b, boolean c, CallbackInfo ci) {
        holder.addDynamicSampler(ShaderDarknessBridge::textureId, "tldbLightmap");
    }

}
