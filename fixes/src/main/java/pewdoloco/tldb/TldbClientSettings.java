package pewdoloco.tldb;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Local presentation settings; never synchronized to or read by game mechanics. */
public final class TldbClientSettings {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue HIDE_MOB_ARMOR_GLINT;
    private static final ModConfigSpec.BooleanValue HIDE_MOB_HELD_ITEM_GLINT;
    private static final ModConfigSpec.BooleanValue FAST_IRIS_HELD_ITEM_VERTICES;
    private static final ModConfigSpec.BooleanValue CACHE_IRIS_HELD_ITEM_SERIALIZER;
    static {
        var builder = new ModConfigSpec.Builder();
        HIDE_MOB_ARMOR_GLINT = builder.comment("Hide only the enchantment overlay on worn humanoid mob armor. Enchantments remain intact.")
                .translation("tldb.config.hide_mob_armor_glint")
                .define("hideMobArmorGlint", true);
        HIDE_MOB_HELD_ITEM_GLINT = builder.comment("Hide the enchantment overlay on items held by mobs; never modifies the item.")
                .translation("tldb.config.hide_mob_held_item_glint")
                .define("hideMobHeldItemGlint", true);
        FAST_IRIS_HELD_ITEM_VERTICES = builder.comment("Use the existing Iris entity vertex serializer for mob-held items with the verified Sodium/Iris versions. Local rendering only.")
                .translation("tldb.config.fast_iris_held_item_vertices")
                .define("fastIrisHeldItemVertices", true);
        CACHE_IRIS_HELD_ITEM_SERIALIZER = builder.comment("Cache the verified Iris mob-held-item serializer on Render thread; registration invalidates the cache. Local rendering only.")
                .translation("tldb.config.cache_iris_held_item_serializer")
                .define("cacheIrisHeldItemSerializer", true);
        SPEC = builder.build();
    }
    private TldbClientSettings() {}
    public static boolean cacheIrisHeldItemSerializer() {
        return SPEC.isLoaded() && CACHE_IRIS_HELD_ITEM_SERIALIZER.get();
    }
    public static boolean fastIrisHeldItemVertices() {
        return SPEC.isLoaded() && FAST_IRIS_HELD_ITEM_VERTICES.get();
    }
    public static boolean hideMobArmorGlint() {
        return !SPEC.isLoaded() || HIDE_MOB_ARMOR_GLINT.get();
    }
    public static void setHideMobArmorGlint(boolean hide) {
        HIDE_MOB_ARMOR_GLINT.set(hide);
        SPEC.save();
    }
    public static boolean hideMobHeldItemGlint() {
        return !SPEC.isLoaded() || HIDE_MOB_HELD_ITEM_GLINT.get();
    }
    public static void setHideMobGlint(boolean hide) {
        HIDE_MOB_ARMOR_GLINT.set(hide);
        HIDE_MOB_HELD_ITEM_GLINT.set(hide);
        SPEC.save();
    }
}
