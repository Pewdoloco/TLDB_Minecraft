package pewdoloco.tldb.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.caffeinemc.mods.sodium.api.vertex.serializer.VertexSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import pewdoloco.tldb.client.IrisHeldItemVertices;
import pewdoloco.tldb.client.IrisVertexCache;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.vertex.serializers.VertexSerializerRegistryImpl", remap = false)
public abstract class IrisVertexCacheMixin {
    @Unique private final AtomicLong tldb$generation = new AtomicLong();
    @Unique private final AtomicInteger tldb$registrations = new AtomicInteger();
    // Accessed only on Render thread. Registration invalidates through the atomic generation.
    @Unique private IrisVertexCache.Entry tldb$lastSerializer;

    @WrapMethod(method = "get")
    private VertexSerializer tldb$get(VertexFormat source, VertexFormat destination, Operation<VertexSerializer> original) {
        if (!RenderSystem.isOnRenderThread() || !IrisHeldItemVertices.isMobFormatPair(source, destination))
            return original.call(source, destination);
        if (!IrisVertexCache.enabled()) {
            IrisVertexCache.bypass(); return original.call(source, destination);
        }
        long generation = tldb$generation.get();
        var cached = tldb$lastSerializer;
        if (tldb$registrations.get() == 0 && cached != null && cached.generation() == generation
                && cached.source() == source && cached.destination() == destination) {
            IrisVertexCache.hit(); return (VertexSerializer) cached.serializer();
        }
        IrisVertexCache.miss();
        var serializer = original.call(source, destination);
        if (serializer != null && tldb$registrations.get() == 0 && tldb$generation.get() == generation)
            tldb$lastSerializer = new IrisVertexCache.Entry(source, destination, generation, serializer);
        return serializer;
    }

    @WrapMethod(method = "registerSerializer")
    private void tldb$register(VertexFormat source, VertexFormat destination, VertexSerializer serializer, Operation<Void> original) {
        tldb$registrations.incrementAndGet(); tldb$generation.incrementAndGet();
        try { original.call(source, destination, serializer); }
        finally { tldb$generation.incrementAndGet(); tldb$registrations.decrementAndGet(); }
    }
}
