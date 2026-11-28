package pewdoloco.tldb.mixin.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import pewdoloco.tldb.client.IrisHeldItemVertices;

@Mixin(value = BufferBuilder.class, remap = false)
public abstract class IrisHeldItemVerticesMixin {
    @Shadow @Final private VertexFormat format;
    @Shadow @Final private VertexFormat.Mode mode;

    // Implements Sodium's inherited interface default. No method exists on vanilla BufferBuilder.
    // All other formats keep Sodium 0.8.13's exact-format guard.
    public boolean canUseIntrinsics(VertexFormat source) {
        return source == format || mode == VertexFormat.Mode.QUADS && IrisHeldItemVertices.allow(source, format);
    }
}
