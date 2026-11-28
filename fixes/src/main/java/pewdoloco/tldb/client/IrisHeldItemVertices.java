package pewdoloco.tldb.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.world.entity.Mob;
import net.neoforged.fml.ModList;
import pewdoloco.tldb.TldbClientSettings;

/** Bridge for the exact converter already registered by the verified Iris/Sodium pair. */
public final class IrisHeldItemVertices {
    private static Boolean testEnabled;
    private static long accepted, rejected;
    private static boolean measuring;
    private IrisHeldItemVertices() {}
    public static void override(Boolean enabled) { testEnabled = enabled; }
    public static void begin() { accepted = rejected = 0; measuring = true; }
    public static long[] end() { measuring = false; return new long[] {accepted, rejected}; }
    public static boolean supportedVersions() { return Compatibility.SUPPORTED; }
    public static boolean isMobFormatPair(VertexFormat source, VertexFormat destination) {
        return source == DefaultVertexFormat.NEW_ENTITY && HeldItemGlintContext.owner() instanceof Mob
                && Compatibility.SUPPORTED && IrisFormat.matches(destination);
    }
    public static boolean allow(VertexFormat source, VertexFormat destination) {
        if (source == destination) return true;
        if (source != DefaultVertexFormat.NEW_ENTITY || !(HeldItemGlintContext.owner() instanceof Mob)
                || !Compatibility.SUPPORTED) return false;
        if (!IrisFormat.matches(destination)) return false;
        boolean enabled = testEnabled != null ? testEnabled : TldbClientSettings.fastIrisHeldItemVertices();
        if (measuring) { if (enabled) accepted++; else rejected++; }
        return enabled;
    }
    private static final class IrisFormat {
        static boolean matches(VertexFormat format) {
            return format == net.irisshaders.iris.vertices.IrisVertexFormats.ENTITY;
        }
    }
    private static final class Compatibility {
        static final boolean SUPPORTED = version("iris").equals("1.8.14-beta.1+mc1.21.1")
                && version("sodium").equals("0.8.13+mc1.21.1");
        private static String version(String id) {
            return ModList.get().getModContainerById(id)
                    .map(container -> container.getModInfo().getVersion().toString()).orElse("");
        }
    }
}
