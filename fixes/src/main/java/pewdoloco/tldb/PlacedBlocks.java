package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

/**
 * Блоки, недавно поставленные игроками (20 минут, только в памяти сервера — после перезапуска забываются).
 * Шахтёр, который не видит игрока (идёт по памяти или на звук), может ломать только такие блоки —
 * баррикады, а не толщу породы.
 */
public final class PlacedBlocks {
    private static final long TTL = 20 * 60 * 20;
    private static final Map<ResourceKey<Level>, Map<Long, Long>> PLACED = new HashMap<>();

    private PlacedBlocks() {}

    public static synchronized void record(Level level, BlockPos pos) {
        Map<Long, Long> m = PLACED.computeIfAbsent(level.dimension(), k -> new HashMap<>());
        long now = level.getGameTime();
        m.put(pos.asLong(), now);
        if (m.size() > 50_000) m.values().removeIf(t -> now - t > TTL);
    }

    public static synchronized boolean isRecent(Level level, BlockPos pos) {
        if (pos == null) return false;
        Map<Long, Long> m = PLACED.get(level.dimension());
        Long t = m == null ? null : m.get(pos.asLong());
        return t != null && level.getGameTime() - t <= TTL;
    }
}
