package pewdoloco.tldb.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.caffeinemc.mods.sodium.api.vertex.serializer.VertexSerializer;
import net.caffeinemc.mods.sodium.client.render.vertex.serializers.VertexSerializerRegistryImpl;
import net.irisshaders.iris.vertices.IrisVertexFormats;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Isolated registries: never replaces a serializer in the renderer's global registry. */
final class IrisVertexCacheChecks {
    private IrisVertexCacheChecks() {}
    static boolean verify() throws Exception {
        var source = DefaultVertexFormat.NEW_ENTITY;
        var destination = IrisVertexFormats.ENTITY;
        VertexSerializer first = (a, b, count) -> {};
        VertexSerializer second = (a, b, count) -> {};
        VertexSerializer third = (a, b, count) -> {};
        var registry = new VertexSerializerRegistryImpl();
        registry.registerSerializer(source, destination, first);
        if (registry.get(source, destination) != first || registry.get(source, destination) != first) return false;
        registry.registerSerializer(source, destination, second);
        if (registry.get(source, destination) != second || registry.get(source, destination) != second) return false;
        CompletableFuture.runAsync(() -> registry.registerSerializer(source, destination, third)).get(2, TimeUnit.SECONDS);
        if (registry.get(source, destination) != third || registry.get(source, destination) != third) return false;
        registry.registerSerializer(source, source, second);
        if (registry.get(source, source) != second) return false;
        var separate = new VertexSerializerRegistryImpl();
        separate.registerSerializer(source, destination, first);
        return separate.get(source, destination) == first && registry.get(source, destination) == third;
    }
}
