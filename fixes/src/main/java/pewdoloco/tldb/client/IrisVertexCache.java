package pewdoloco.tldb.client;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.world.entity.Mob;
import pewdoloco.tldb.TldbClientSettings;

/** Counters/override belong to the dev comparison; production cache lives on each registry. */
public final class IrisVertexCache {
    public record Entry(VertexFormat source, VertexFormat destination, long generation, Object serializer) {}
    private static Boolean testEnabled;
    private static boolean measuring;
    private static long hits, misses, bypasses;
    private IrisVertexCache() {}
    public static void override(Boolean enabled) { testEnabled = enabled; }
    public static boolean enabled() { return testEnabled != null ? testEnabled : TldbClientSettings.cacheIrisHeldItemSerializer(); }
    public static void begin() { hits = misses = bypasses = 0; measuring = true; }
    public static long[] end() { measuring = false; return new long[] {hits, misses, bypasses}; }
    public static void hit() { if (measuring) hits++; }
    public static void miss() { if (measuring) misses++; }
    public static void bypass() { if (measuring) bypasses++; }
    public static boolean verify(Mob owner) {
        if (!IrisHeldItemVertices.supportedVersions()) return false;
        var previousOwner = HeldItemGlintContext.owner();
        var previousOverride = testEnabled;
        try {
            HeldItemGlintContext.set(owner); testEnabled = true; begin();
            boolean valid = IrisVertexCacheChecks.verify();
            var counts = end();
            return valid && counts[0] >= 3 && counts[1] >= 4;
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().error("[TLDB CACHE] Invalidation check failed", e);
            return false;
        } finally {
            end(); testEnabled = previousOverride; HeldItemGlintContext.set(previousOwner);
        }
    }
}
