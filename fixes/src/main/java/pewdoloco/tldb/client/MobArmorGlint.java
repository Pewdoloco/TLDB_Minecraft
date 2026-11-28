package pewdoloco.tldb.client;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import pewdoloco.tldb.TldbClientSettings;
import pewdoloco.tldb.TldbFixes;
import java.util.*;

@EventBusSubscriber(modid = TldbFixes.MOD_ID, value = Dist.CLIENT)
public final class MobArmorGlint {
    private static Boolean testHide;
    private static boolean running, confirmed, measuring, passed;
    private static boolean verticesMode;
    private static boolean cacheMode, cacheRegistrationPass;
    private static int ticks, stage, setup;
    private static long shown, hidden, otherShown;
    private static long heldShown, heldHidden, otherHeldShown;
    private static final List<Map<String, Object>> results = new ArrayList<>();
    private record ArmorSnapshot(LivingEntity entity, List<ItemStack> armor) {}
    private static final List<ArmorSnapshot> armor = new ArrayList<>();
    private MobArmorGlint() {}

    public static boolean isRunning() { return running; }
    public static void confirmSession() { if (running) confirmed = true; }
    public static boolean allow(LivingEntity entity, boolean original) {
        boolean hide = testHide != null ? testHide : TldbClientSettings.hideMobArmorGlint();
        boolean allowed = original && (!(entity instanceof Mob) || !hide);
        if (measuring && original) {
            if (!(entity instanceof Mob)) otherShown++;
            else if (allowed) shown++;
            else hidden++;
        }
        return allowed;
    }
    public static boolean allowHeld(LivingEntity entity, boolean original) {
        boolean hide = testHide != null ? testHide : TldbClientSettings.hideMobHeldItemGlint();
        boolean allowed = original && (!(entity instanceof Mob) || !hide);
        if (measuring && original) {
            if (!(entity instanceof Mob)) otherHeldShown++;
            else if (allowed) heldShown++;
            else heldHidden++;
        }
        return allowed;
    }

    private static void message(String text) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.sendSystemMessage(Component.literal(text));
        com.mojang.logging.LogUtils.getLogger().info("[TLDB GLINT] {}", text);
    }

    @SubscribeEvent public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tldb_glint")
                .then(Commands.literal("hide").executes(c -> set(true)))
                .then(Commands.literal("show").executes(c -> set(false)))
                .then(Commands.literal("status").executes(c -> {
                    message("Сияние мобов: броня " + (TldbClientSettings.hideMobArmorGlint() ? "скрыта" : "видна")
                            + "; предметы в руках " + (TldbClientSettings.hideMobHeldItemGlint() ? "скрыты" : "видны")); return 1;
                }))
                .then(Commands.literal("compare").executes(c -> start(false, false)))
                .then(Commands.literal("vertices").executes(c -> start(true, false)))
                .then(Commands.literal("cache").executes(c -> start(true, true)))
                .then(Commands.literal("stop").executes(c -> { finish(); return 1; })));
    }
    private static int set(boolean hide) {
        if (running) { message("Сначала заверши сравнение: /tldb_glint stop"); return 0; }
        TldbClientSettings.setHideMobGlint(hide);
        message("Сияние брони и предметов в руках мобов " + (hide ? "скрыто" : "включено") + ". Зачарования сохранены.");
        return 1;
    }
    private static int start(boolean vertices, boolean cache) {
        var game = Minecraft.getInstance();
        if (running || VisualChecks.isRunning() || game.player == null || !game.player.hasPermissions(2)) return 0;
        running = true; confirmed = false; measuring = false; passed = true;
        verticesMode = vertices;
        cacheMode = cache; cacheRegistrationPass = false;
        ticks = 0; stage = 0; setup = -1; results.clear();
        game.player.connection.sendCommand("function tldb_testkit:v11/visuals");
        game.player.connection.sendCommand("tldb dev visuals begin");
        message((cacheMode ? "Сравнение кэша Iris–Sodium" : verticesMode ? "Сравнение Iris–Sodium" : "Сравнение сияния") + ": 4 этапа по 8 секунд после подготовки. Остановка — /tldb_glint stop.");
        return 1;
    }
    private static void snapshot() {
        armor.clear();
        for (var entity : Minecraft.getInstance().level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || entity.getX() < 1400 || entity.getX() > 1432
                    || entity.getZ() < 1200 || entity.getZ() > 1232 || entity.getY() < 235 || entity.getY() > 248) continue;
            var copies = new ArrayList<ItemStack>();
            living.getArmorSlots().forEach(stack -> copies.add(stack.copy()));
            living.getHandSlots().forEach(stack -> copies.add(stack.copy()));
            armor.add(new ArmorSnapshot(living, copies));
        }
    }
    private static boolean armorIntact() {
        if (armor.size() < 33) return false; // 32 mobs plus the non-Mob armor-stand control.
        for (var saved : armor) {
            int slot = 0;
            for (var stack : saved.entity().getArmorSlots()) {
                if (!ItemStack.matches(stack, saved.armor().get(slot++))) return false;
            }
            for (var stack : saved.entity().getHandSlots()) {
                if (!ItemStack.matches(stack, saved.armor().get(slot++))) return false;
            }
        }
        return true;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!running) return;
        var game = Minecraft.getInstance();
        if (game.player == null || game.level == null) { finish(); return; }
        if (game.screen != null) return;
        try {
            if (setup < 0) {
                if (confirmed && game.player.isSpectator()) { setup = 80; ticks = 0; }
                else if (++ticks > 400) { message("FAIL: нет подтверждения dev-сервера."); finish(); }
                return;
            }
            if (setup > 0) {
                if (--setup == 0) {
                    game.player.connection.sendCommand("function tldb_testkit:v11/glint");
                    testHide = verticesMode; ticks = 0;
                }
                return;
            }
            ticks++;
            if (ticks == 1) {
                testHide = verticesMode || stage % 2 == 1;
                IrisHeldItemVertices.override(verticesMode ? cacheMode || stage % 2 == 1 : null);
                IrisVertexCache.override(cacheMode ? stage % 2 == 1 : null);
            }
            if (ticks == 80) {
                snapshot(); shown = hidden = otherShown = heldShown = heldHidden = otherHeldShown = 0;
                if (cacheMode && stage == 0) {
                    var owner = armor.stream().map(ArmorSnapshot::entity).filter(e -> e instanceof Mob).map(e -> (Mob) e).findFirst();
                    cacheRegistrationPass = owner.isPresent() && IrisVertexCache.verify(owner.get());
                    message("Обновление кэша при регистрации (в том числе из другого потока): " + cacheRegistrationPass);
                }
                measuring = true; FrameChecks.begin();
                IrisHeldItemVertices.begin();
                IrisVertexCache.begin();
            }
            if (ticks < 160) return;
            measuring = false;
            var result = FrameChecks.end("glint-" + (testHide ? "hidden" : "shown") + "-" + stage);
            var vertices = IrisHeldItemVertices.end();
            var cache = IrisVertexCache.end();
            if (verticesMode) {
                result.put("scene", (cacheMode ? "cache-" : "vertices-") + (stage % 2 == 1 ? "fast" : "reference") + "-" + stage);
                boolean used = cacheMode || stage % 2 == 1 ? vertices[0] > 0 && vertices[1] == 0 : vertices[1] > 0 && vertices[0] == 0;
                result.put("fast_path_pass", used); passed &= used;
                result.put("fast_path_accepted", vertices[0]); result.put("fast_path_rejected", vertices[1]);
                if (cacheMode) {
                    boolean cachePass = stage % 2 == 1 ? cache[0] > 0 && cache[2] == 0 : cache[2] > 0 && cache[0] == 0;
                    result.put("cache_hits", cache[0]); result.put("cache_misses", cache[1]); result.put("cache_bypasses", cache[2]);
                    result.put("cache_pass", cachePass); result.put("cache_registration_pass", cacheRegistrationPass);
                    passed &= cachePass && cacheRegistrationPass;
                }
                net.minecraft.client.Screenshot.grab(game.gameDirectory,
                        (cacheMode ? "tldb-cache-" : "tldb-vertices-") + stage + ".png",
                        game.getMainRenderTarget(), ignored -> {});
            }
            boolean intact = armorIntact();
            boolean filter = otherShown > 0 && (testHide ? hidden > 0 && shown == 0 : shown > 0 && hidden == 0);
            boolean heldFilter = otherHeldShown > 0 && (testHide ? heldHidden > 0 && heldShown == 0 : heldShown > 0 && heldHidden == 0);
            passed &= intact && filter && heldFilter;
            result.put("mob_glint_draws", shown); result.put("mob_glint_skipped", hidden);
            result.put("control_glint_draws", otherShown); result.put("armor_unchanged", intact);
            result.put("filter_pass", filter); results.add(result);
            result.put("mob_held_glint_draws", heldShown); result.put("mob_held_glint_skipped", heldHidden);
            result.put("control_held_glint_draws", otherHeldShown); result.put("held_filter_pass", heldFilter);
            result.put("equipment_unchanged", intact);
            message((cacheMode ? (stage % 2 == 1 ? "Кэш включён" : "Кэш выключен") : verticesMode ? (stage % 2 == 1 ? "Быстрый путь" : "Обычный путь") : testHide ? "Сияние скрыто" : "Сияние видно") + ": "
                    + Math.round((double) result.getOrDefault("average_fps", 0d)) + " FPS; экипировка сохранена=" + intact + "; фильтры=" + (filter && heldFilter));
            if (++stage == 4) {
                var path = game.gameDirectory.toPath().resolve(cacheMode ? "screenshots/tldb-cache-compare.json" : verticesMode ? "screenshots/tldb-vertices-compare.json" : "screenshots/tldb-glint-compare.json");
                java.nio.file.Files.createDirectories(path.getParent());
                java.nio.file.Files.writeString(path, new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(results));
                message((cacheMode ? "CACHE " : verticesMode ? "VERTICES " : "GLINT ") + (passed ? "COMPLETE" : "FAIL") + ": compare.json сохранён; настройка возвращается.");
                finish();
            } else ticks = 0;
        } catch (Exception ex) { message("FAIL: " + ex); finish(); }
    }
    private static void finish() {
        var player = Minecraft.getInstance().player;
        if (running && player != null) {
            player.connection.sendCommand("tldb dev visuals end");
            player.connection.sendCommand("function tldb_testkit:v11/visual/unload");
        }
        if (running) FrameChecks.cancel();
        IrisHeldItemVertices.end(); IrisHeldItemVertices.override(null);
        IrisVertexCache.end(); IrisVertexCache.override(null);
        running = false; measuring = false; testHide = null; armor.clear();
    }
}
