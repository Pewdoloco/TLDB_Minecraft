package pewdoloco.tldb.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import pewdoloco.tldb.TldbFixes;
import java.util.*;

/** Frame intervals after scene warm-up, including stalls that a current FPS counter hides. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID, value = Dist.CLIENT)
public final class FrameChecks {
    private static final List<Long> samples = new ArrayList<>();
    private static boolean running;
    private static long last;
    private static long oldGc;
    private FrameChecks() {}

    private static long gcTime() {
        return java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(bean -> Math.max(0, bean.getCollectionTime())).sum();
    }

    public static void begin() {
        samples.clear();
        last = 0;
        oldGc = gcTime();
        running = true;
    }

    public static void cancel() { running = false; samples.clear(); last = 0; }

    @SubscribeEvent public static void frame(RenderFrameEvent.Post event) {
        if (!running) return;
        var game = Minecraft.getInstance();
        if (game.screen != null || game.level == null) { last = 0; return; }
        long now = System.nanoTime();
        if (last != 0) samples.add(now - last);
        last = now;
    }

    public static Map<String, Object> end(String scene) {
        running = false;
        var result = new LinkedHashMap<String, Object>();
        result.put("scene", scene);
        result.put("frames", samples.size());
        result.put("gc_ms", gcTime() - oldGc);
        var game = Minecraft.getInstance();
        result.put("width", game.getWindow().getWidth());
        result.put("height", game.getWindow().getHeight());
        if (!samples.isEmpty()) {
            samples.sort(Long::compare);
            double total = samples.stream().mapToDouble(Long::doubleValue).sum();
            int slow = Math.max(1, (int) Math.ceil(samples.size() * .01));
            double slowTotal = samples.subList(samples.size() - slow, samples.size()).stream().mapToDouble(Long::doubleValue).sum();
            result.put("seconds", total / 1e9);
            result.put("average_fps", samples.size() * 1e9 / total);
            result.put("one_percent_low_fps", slow * 1e9 / slowTotal);
            result.put("p50_ms", percentile(.50));
            result.put("p95_ms", percentile(.95));
            result.put("p99_ms", percentile(.99));
            result.put("max_ms", samples.getLast() / 1e6);
            result.put("frames_over_16_7ms", samples.stream().filter(ns -> ns > 16_666_667).count());
        }
        com.mojang.logging.LogUtils.getLogger().info("[TLDB PERF] {}", result);
        return result;
    }

    private static double percentile(double p) {
        return samples.get(Math.min(samples.size() - 1, (int) Math.ceil(samples.size() * p) - 1)) / 1e6;
    }
}
