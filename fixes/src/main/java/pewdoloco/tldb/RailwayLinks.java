package pewdoloco.tldb;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** One record per coupling, independent of when either cart's chunk loads. */
final class RailwayLinks extends SavedData {
    private static final Factory<RailwayLinks> FACTORY = new Factory<>(RailwayLinks::new, RailwayLinks::load, null);
    private final Map<UUID, UUID> followers = new HashMap<>();
    private final Map<UUID, UUID> leaders = new HashMap<>();

    static RailwayLinks in(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, "tldb_railway_links");
    }

    UUID ahead(UUID cart) {
        return leaders.get(cart);
    }

    UUID behind(UUID cart) {
        return followers.get(cart);
    }

    boolean connect(UUID leader, UUID follower) {
        if (leader.equals(follower) || followers.containsKey(leader) || leaders.containsKey(follower)) return false;
        for (UUID previous = ahead(leader); previous != null; previous = ahead(previous)) {
            if (previous.equals(follower)) return false;
        }
        followers.put(leader, follower);
        leaders.put(follower, leader);
        setDirty();
        return true;
    }

    boolean disconnect(UUID leader, UUID follower) {
        if (leader == null || follower == null || !followers.remove(leader, follower)) return false;
        leaders.remove(follower);
        setDirty();
        return true;
    }

    private static RailwayLinks load(CompoundTag data, HolderLookup.Provider registries) {
        var links = new RailwayLinks();
        for (Tag entry : data.getList("Links", Tag.TAG_COMPOUND)) {
            if (entry instanceof CompoundTag pair && pair.hasUUID("Front") && pair.hasUUID("Rear")) {
                links.connect(pair.getUUID("Front"), pair.getUUID("Rear"));
            }
        }
        links.setDirty(false);
        return links;
    }

    @Override
    public CompoundTag save(CompoundTag data, HolderLookup.Provider registries) {
        var entries = new ListTag();
        followers.forEach((front, rear) -> {
            var pair = new CompoundTag();
            pair.putUUID("Front", front);
            pair.putUUID("Rear", rear);
            entries.add(pair);
        });
        data.put("Links", entries);
        return data;
    }
}
