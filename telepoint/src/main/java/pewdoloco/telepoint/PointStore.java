package pewdoloco.telepoint;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Map;
import java.util.TreeMap;

/** Точки хранятся в мире (data/telepoints.dat), общие для всех измерений. */
public final class PointStore extends SavedData {
    public record Point(String name, ResourceKey<Level> dimension, double x, double y, double z, float yaw, float pitch) {}

    private final Map<String, Point> points = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    public static PointStore get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(PointStore::new, PointStore::load, null), "telepoints");
    }

    public Map<String, Point> all() {
        return points;
    }

    public Point find(String name) {
        return points.get(name);
    }

    public void put(Point p) {
        points.put(p.name(), p);
        setDirty();
    }

    public boolean remove(String name) {
        boolean removed = points.remove(name) != null;
        if (removed) setDirty();
        return removed;
    }

    public int clear() {
        int n = points.size();
        points.clear();
        setDirty();
        return n;
    }

    private static PointStore load(CompoundTag tag, HolderLookup.Provider registries) {
        PointStore store = new PointStore();
        ListTag list = tag.getList("points", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            ResourceKey<Level> dim = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(t.getString("dim")));
            store.points.put(t.getString("name"), new Point(t.getString("name"), dim,
                    t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), t.getFloat("yaw"), t.getFloat("pitch")));
        }
        return store;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Point p : points.values()) {
            CompoundTag t = new CompoundTag();
            t.putString("name", p.name());
            t.putString("dim", p.dimension().location().toString());
            t.putDouble("x", p.x());
            t.putDouble("y", p.y());
            t.putDouble("z", p.z());
            t.putFloat("yaw", p.yaw());
            t.putFloat("pitch", p.pitch());
            list.add(t);
        }
        tag.put("points", list);
        return tag;
    }
}
