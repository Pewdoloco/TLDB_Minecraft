package pewdoloco.tldb.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import pewdoloco.tldb.TldbFixes;

import java.nio.file.Files;
import java.nio.file.Path;

/** Client-side rendering checks, started explicitly by an operator. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID, value = Dist.CLIENT)
public final class VisualChecks {
    private static final String[] SCENES = {"cave_dark", "cave_torch", "moon_full", "moon_new", "water_shore", "water_below", "darkness", "night_vision", "busy_cave"};
    private static String pack;
    private static int stage;
    private static int ticks;
    private static boolean running;
    private static boolean waitingForBegin;
    private static boolean oldHideGui;
    private static boolean oldDisableWithShaders;
    private static boolean oldEnableMod;
    private static Path irisFile;
    private static Path recoveryFile;
    private static byte[] originalIris;
    private static boolean sessionConfirmed;
    private static boolean recoveryChecked;
    private static final java.util.List<String> captures = new java.util.ArrayList<>();
    private static String startedAt;
    private static boolean completed;
    private static final java.util.List<java.util.Map<String, Object>> frames = new java.util.ArrayList<>();
    private static String shaderHash;

    private VisualChecks() {}
    public static boolean isRunning() { return running; }

    public static void confirmSession() {
        if (running && waitingForBegin) sessionConfirmed = true;
    }

    private static String safePack() { return pack.replaceAll("[^A-Za-z0-9._-]", "_"); }

    private static void manifest() throws java.io.IOException {
        var path = Minecraft.getInstance().gameDirectory.toPath().resolve("screenshots/tldb-visual-" + safePack() + ".json");
        Files.createDirectories(path.getParent());
        var report = new java.util.LinkedHashMap<String, Object>();
        report.put("schema", "more_darkness-enableMod-v1");
        report.put("started_at", startedAt);
        report.put("completed", completed);
        report.put("pack", pack);
        report.put("captures", captures);
        report.put("frame_times", frames);
        report.put("shader_sha256", shaderHash);
        Files.writeString(path, new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(report));
    }

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tldb_visual")
                .then(Commands.literal("start")
                        .then(Commands.argument("pack", StringArgumentType.greedyString()).executes(context ->
                                start(StringArgumentType.getString(context, "pack")))))
                .then(Commands.literal("stop").executes(context -> { finish(); return 1; })));
    }

    private static Object darknessConfig() throws ReflectiveOperationException {
        return Class.forName("com.payangar.moredarkness.config.MoreDarknessConfig").getMethod("getInstance").invoke(null);
    }

    private static void forceDarkness(boolean force) throws ReflectiveOperationException {
        Object config = darknessConfig();
        config.getClass().getField("disableWithShaders").setBoolean(config, false);
        config.getClass().getField("enableMod").setBoolean(config, force);
    }

    private static void selectShader(String name) throws ReflectiveOperationException {
        Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
        Object config = iris.getMethod("getIrisConfig").invoke(null);
        config.getClass().getMethod("setShaderPackName", String.class).invoke(config, name.equals("baseline") ? "" : name);
        config.getClass().getMethod("setShadersEnabled", boolean.class).invoke(config, !name.equals("baseline"));
        config.getClass().getMethod("save").invoke(config);
        iris.getMethod("reload").invoke(null);
        if (!name.equals("baseline") && (boolean) iris.getMethod("isFallback").invoke(null)) {
            throw new IllegalStateException("Iris перешёл на резервный рендер — проверь журнал шейдера");
        }
    }

    private static void message(String text) {
        var game = Minecraft.getInstance();
        if (game.player != null) game.player.sendSystemMessage(Component.literal(text));
        com.mojang.logging.LogUtils.getLogger().info("[TLDB VISUAL] {}", text);
    }

    private static int start(String name) {
        var game = Minecraft.getInstance();
        if (running || MobArmorGlint.isRunning() || game.player == null || !game.player.hasPermissions(2)) return 0;
        if (!name.equals("baseline") && (!Path.of(name).getFileName().toString().equals(name)
                || !Files.isRegularFile(game.gameDirectory.toPath().resolve("shaderpacks").resolve(name)))) {
            message("Укажи baseline или имя ZIP из shaderpacks.");
            return 0;
        }
        try {
            irisFile = game.gameDirectory.toPath().resolve("config/iris.properties");
            recoveryFile = game.gameDirectory.toPath().resolve("config/tldb_visual_iris.backup");
            if (Files.exists(recoveryFile)) {
                Files.write(irisFile, Files.readAllBytes(recoveryFile));
                Files.delete(recoveryFile);
                Class.forName("net.irisshaders.iris.Iris").getMethod("reload").invoke(null);
            }
            originalIris = Files.readAllBytes(irisFile);
            Files.write(recoveryFile, originalIris);
            Object config = darknessConfig();
            oldDisableWithShaders = config.getClass().getField("disableWithShaders").getBoolean(config);
            oldEnableMod = config.getClass().getField("enableMod").getBoolean(config);
            oldHideGui = game.options.hideGui;
            pack = name;
            captures.clear();
            frames.clear();
            shaderHash = name.equals("baseline") ? "baseline" : java.util.HexFormat.of().formatHex(
                    java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(
                            game.gameDirectory.toPath().resolve("shaderpacks").resolve(name))));
            startedAt = java.time.Instant.now().toString();
            completed = false;
            sessionConfirmed = false;
            manifest();
            stage = 0;
            ticks = 0;
            running = true;
            waitingForBegin = true;
            game.player.connection.sendCommand("function tldb_testkit:v11/visuals");
            game.player.connection.sendCommand("tldb dev visuals begin");
            message("Начат автоматический визуальный прогон. Остановка — /tldb_visual stop.");
            return 1;
        } catch (Exception exception) {
            message("Ошибка начала теста: " + exception);
            finish();
            return 0;
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!recoveryChecked && !running) {
            recoveryChecked = true;
            try {
                var directory = Minecraft.getInstance().gameDirectory.toPath();
                var backup = directory.resolve("config/tldb_visual_iris.backup");
                if (Files.exists(backup)) {
                    Files.write(directory.resolve("config/iris.properties"), Files.readAllBytes(backup));
                    Class.forName("net.irisshaders.iris.Iris").getMethod("reload").invoke(null);
                    Files.delete(backup);
                    message("Восстановлены настройки Iris после прерванного теста.");
                }
            } catch (Exception exception) {
                message("Не удалось восстановить Iris: " + exception);
            }
        }
        if (!running) return;
        var game = Minecraft.getInstance();
        if (game.player == null || game.level == null) { finish(); return; }
        if (game.screen != null) return;
        ticks++;
        try {
            if (waitingForBegin) {
                if (sessionConfirmed && game.player.isSpectator() && game.level.hasChunkAt(new BlockPos(1416, 236, 1204))) {
                    selectShader(pack);
                    waitingForBegin = false;
                    ticks = 0;
                } else if (ticks > 1200) {
                    message("Не получено подтверждение сервера/сцены. Проверь tldb_testkit и права оператора.");
                    finish();
                }
                return;
            }
            if (ticks == 1) {
                forceDarkness(stage >= SCENES.length);
                game.options.hideGui = true;
                game.player.connection.sendCommand("function tldb_testkit:v11/visual/" + SCENES[stage % SCENES.length]);
            }
            if (ticks == 80) FrameChecks.begin();
            if (ticks >= 100 && ticks < 160 && ticks % 20 == 0 && SCENES[stage % SCENES.length].equals("darkness")) {
                capture("-t" + ticks);
            }
            if (ticks < 160) return;
            frames.add(FrameChecks.end("md" + (stage >= SCENES.length ? 1 : 0) + "-" + SCENES[stage % SCENES.length]));
            capture("");
            if (SCENES[stage % SCENES.length].equals("busy_cave")) {
                game.player.connection.sendCommand("function tldb_testkit:v11/visual/busy_clean");
            }
            stage++;
            ticks = 0;
            if (stage >= SCENES.length * 2) {
                completed = true;
                message("COMPLETE " + pack + " samples=" + stage);
                finish();
            }
        } catch (Exception exception) {
            message("FAIL " + exception);
            finish();
        }
    }

    private static void capture(String suffix) {
        var game = Minecraft.getInstance();
        String file = "tldb-visual-" + safePack()
                + "-md" + (stage >= SCENES.length ? "1" : "0") + "-" + SCENES[stage % SCENES.length] + suffix + ".png";
        Screenshot.grab(game.gameDirectory, file, game.getMainRenderTarget(), ignored -> {});
        captures.add(file);
        message("CAPTURE " + file + " fps=" + game.getFps() + " camera=" + game.player.position());
    }

    private static void finish() {
        var game = Minecraft.getInstance();
        FrameChecks.cancel();
        if (running && game.player != null) {
            game.player.connection.sendCommand("function tldb_testkit:v11/visual/busy_clean");
            game.player.connection.sendCommand("tldb dev visuals end");
        }
        running = false;
        try {
            if (originalIris != null) {
                Object config = darknessConfig();
                config.getClass().getField("disableWithShaders").setBoolean(config, oldDisableWithShaders);
                config.getClass().getField("enableMod").setBoolean(config, oldEnableMod);
                Files.write(irisFile, originalIris);
                Class.forName("net.irisshaders.iris.Iris").getMethod("reload").invoke(null);
                Files.deleteIfExists(recoveryFile);
                game.options.hideGui = oldHideGui;
                manifest();
            }
        } catch (Exception exception) {
            message("Ошибка восстановления: " + exception + ". Резервная копия настроек Iris — " + recoveryFile);
        } finally {
            originalIris = null;
        }
    }
}
