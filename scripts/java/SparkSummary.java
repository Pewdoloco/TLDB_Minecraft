// TASK-0005: offline reader for the project's pinned Spark 1.10.124 protobuf.
// Run with JDK21 and that existing JAR on the classpath. No Minecraft/bootstrap/network.
import java.nio.file.*;
import java.util.*;
import me.lucko.spark.proto.SparkSamplerProtos;

class SparkSummary {
    static Map<String, Object> map(Object... pairs) {
        var result = new LinkedHashMap<String, Object>();
        for (int i = 0; i < pairs.length; i += 2) result.put((String) pairs[i], pairs[i + 1]);
        return result;
    }

    static String json(Object value) {
        if (value == null) return "null";
        if (value instanceof Number n) return Double.isFinite(n.doubleValue()) ? n.toString() : "null";
        if (value instanceof Boolean) return value.toString();
        if (value instanceof Map<?, ?> m) {
            var parts = new ArrayList<String>();
            m.forEach((k, v) -> parts.add(json(k.toString()) + ":" + json(v)));
            return "{" + String.join(",", parts) + "}";
        }
        if (value instanceof Iterable<?> list) {
            var parts = new ArrayList<String>();
            list.forEach(v -> parts.add(json(v)));
            return "[" + String.join(",", parts) + "]";
        }
        var result = new StringBuilder("\"");
        for (char c : value.toString().toCharArray()) {
            if (c == '"' || c == '\\') result.append('\\').append(c);
            else if (c < 32) result.append(String.format("\\u%04x", (int) c));
            else result.append(c);
        }
        return result.append('"').toString();
    }

    static Map<String, Object> read(Path path) throws Exception {
        SparkSamplerProtos.SamplerData data;
        try (var stream = Files.newInputStream(path)) {
            data = SparkSamplerProtos.SamplerData.parseFrom(stream);
        }
        var m = data.getMetadata();
        if (!data.hasMetadata() || m.getEndTime() <= m.getStartTime() || data.getThreadsCount() == 0)
            throw new IllegalArgumentException("Incomplete execution profile: " + path);
        var threads = new ArrayList<Object>();
        for (var t : data.getThreadsList()) {
            var nodes = new ArrayList<Map<String, Object>>();
            // Spark flattens descendants into this list and links them with childrenRefs.
            // Inclusive weights overlap: never sum them into CPU time or tick duration.
            for (var n : t.getChildrenList()) nodes.add(map("method", n.getClassName() + "." + n.getMethodName(),
                    "inclusive_weight", n.getTimesList().stream().mapToDouble(Double::doubleValue).sum()));
            nodes.sort(Comparator.comparingDouble(n -> -((Number)n.get("inclusive_weight")).doubleValue()));
            threads.add(map("name", t.getName(), "weight", t.getTimesList().stream().mapToDouble(Double::doubleValue).sum(),
                    "top_inclusive", nodes.subList(0, Math.min(15, nodes.size()))));
        }
        var windows = new ArrayList<Object>();
        data.getTimeWindowStatisticsMap().entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> {
            var w = e.getValue();
            windows.add(map("id", e.getKey(), "start_ms", w.getStartTime(), "end_ms", w.getEndTime(),
                    "ticks", w.getTicks(), "tps", w.getTps(), "mspt_median", w.getMsptMedian(),
                    "mspt_max", w.getMsptMax(), "players", w.getPlayers(), "entities", w.getEntities(),
                    "chunks", w.getChunks(), "tile_entities", w.getTileEntities()));
        });
        Object mspt = null, tps = null;
        Long players = null;
        if (m.hasPlatformStatistics()) {
            var s = m.getPlatformStatistics();
            players = s.getPlayerCount();
            if (s.hasMspt() && s.getMspt().hasLast1M()) {
                var a = s.getMspt().getLast1M();
                mspt = map("mean", a.getMean(), "p50", a.getMedian(), "p95", a.getPercentile95(),
                        "min", a.getMin(), "max", a.getMax());
            }
            if (s.hasTps()) tps = s.getTps().getLast1M();
        }
        return map("schema", 1, "start_ms", m.getStartTime(), "end_ms", m.getEndTime(),
                "duration_ms", m.getEndTime() - m.getStartTime(), "ticks", m.getNumberOfTicks(),
                "interval_raw", m.getInterval(), "engine", m.getSamplerEngine().name(),
                "mode", m.getSamplerMode().name(), "players", players,
                "mspt_last_1m", mspt, "tps_last_1m", tps, "windows", windows, "threads", threads);
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Expected one local .sparkprofile");
        System.out.println(json(read(Path.of(args[0]))));
    }
}
