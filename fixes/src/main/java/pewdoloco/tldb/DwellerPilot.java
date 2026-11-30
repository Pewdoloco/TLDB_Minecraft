package pewdoloco.tldb;

import com.google.gson.Gson;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;
import pt.gif.cave_dweller.entity.goals.Roll;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Set;
import java.util.HashSet;
import java.util.WeakHashMap;

/** TASK-0009 / TEST-0027. An opt-in fixture, never an AI fix or a combat test. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class DwellerPilot {
    private static final BlockPos ORIGIN = new BlockPos(1200, 300, 1200);
    private static final int SX = 19, SY = 8, SZ = 9, WINDOW = 600;
    private static final AABB AREA = new AABB(ORIGIN.getX(), ORIGIN.getY(), ORIGIN.getZ(),
            ORIGIN.getX() + SX, ORIGIN.getY() + SY, ORIGIN.getZ() + SZ);
    private static final Gson JSON = new Gson();
    private static final List<String> CASES = List.of("free", "crawl", "solid", "bypass",
            "oak_door_closed", "oak_door_open", "iron_door_closed", "iron_door_open",
            "oak_gate_closed", "oak_gate_open", "oak_trapdoor_closed", "oak_trapdoor_open",
            "iron_trapdoor_closed", "iron_trapdoor_open");
    private static Session active;
    private static final Map<MinecraftServer, Set<String>> retired = new WeakHashMap<>();

    private DwellerPilot() {}

    // TASK-0020: observation only, scoped to the one opt-in fixture mob/server.
    public static boolean tracesPosture(CaveDwellerEntity mob) {
        Session s = active;
        return s != null && s.running && s.traceFailure.isEmpty() && s.mob == mob && !mob.level().isClientSide && Dev.on(s.server);
    }

    private static List<Integer> coordinates(BlockPos p) { return List.of(p.getX(), p.getY(), p.getZ()); }

    private static Map<String, Object> postureContext(CaveDwellerEntity mob) {
        var row = new LinkedHashMap<String, Object>();
        row.put("entity_tick", mob.tickCount);
        row.put("state", mob.getMovementState().name());
        row.put("position", List.of(mob.getX(), mob.getY(), mob.getZ()));
        row.put("bounds", List.of(mob.getBoundingBox().getXsize(), mob.getBoundingBox().getYsize(), mob.getBoundingBox().getZsize()));
        var path = mob.getNavigation().getPath();
        row.put("path", path != null);
        if (path != null) {
            row.put("can_reach", path.canReach());
            row.put("node_index", path.getNextNodeIndex());
            var nodes = new ArrayList<Map<String, Object>>();
            for (int i = Math.max(0, path.getNextNodeIndex() - 1); i < Math.min(path.getNodeCount(), path.getNextNodeIndex() + 1); i++) {
                var n = path.getNode(i);
                nodes.add(Map.of("index", i, "position", coordinates(n.asBlockPos()), "type", n.type.name(),
                        "block", mob.level().getBlockState(n.asBlockPos()).toString()));
            }
            row.put("nodes", nodes);
        }
        var fits = new LinkedHashMap<String, Boolean>();
        for (float height : new float[]{2.7f, 1.7f, .5f}) {
            AABB box = new AABB(mob.getX() - .25, mob.getY(), mob.getZ() - .25,
                    mob.getX() + .25, mob.getY() + height, mob.getZ() + .25);
            fits.put(Float.toString(height), !mob.level().getBlockCollisions(mob, box).iterator().hasNext());
        }
        row.put("current_block_fits", fits);
        return row;
    }

    private static void postureTraceFailed(Exception ex) {
        // Never restore blocks/discard the mob from inside its still-running AI tick.
        active.traceFailure = ex.toString();
        com.mojang.logging.LogUtils.getLogger().error("[TLDB DWELLER PILOT] posture trace failed; deferred fixture abort", ex);
    }

    public static void postureGap(CaveDwellerEntity mob, BlockPos previous, BlockPos next, int gap) {
        if (!tracesPosture(mob)) return;
        try {
            var row = postureContext(mob);
            row.put("previous", coordinates(previous)); row.put("next", coordinates(next)); row.put("gap", gap);
            active.record("posture_gap", row);
        } catch (IOException | RuntimeException ex) { postureTraceFailed(ex); }
    }

    public static void postureRequest(CaveDwellerEntity mob, pt.gif.cave_dweller.entity.MovementState requested, boolean insidePosture) {
        if (!tracesPosture(mob)) return;
        // Bounded by the fixture's 600 ticks; no stack capture on the ordinary per-tick path.
        try {
        String source = "updateMovementPosture";
        if (!insidePosture) {
            source = "external";
            for (StackTraceElement e : Thread.currentThread().getStackTrace())
                if (e.getClassName().equals("pt.gif.cave_dweller.entity.goals.CaveDwellerChaseGoal") && e.getMethodName().equals("stop"))
                    source = "CaveDwellerChaseGoal.stop";
        }
        var row = postureContext(mob);
        row.put("requested", requested.name()); row.put("source", source);
        active.record("posture_request", row);
        } catch (IOException | RuntimeException ex) { postureTraceFailed(ex); }
    }

    private static final class Session {
        final MinecraftServer server;
        final CompoundTag snapshot;
        final String tag;
        final Path report;
        final Map<String, Integer> passes = new LinkedHashMap<>();
        CaveDwellerEntity mob;
        String test, outcome = "", problem = "";
        String collisionCause = "";
        String traceFailure = "";
        BlockPos breakPos;
        int breakTick = -1;
        boolean dropClaimed;
        net.minecraft.world.item.Item breakItem;
        int ticks, attempt;
        long started;
        boolean running, observed, crossed, fled;
        BlockState[] baseline;
        net.minecraft.world.phys.Vec3 previous;
        AABB previousBox;
        boolean previousOnGround;
        final List<Map<String, Object>> shapeChanges = new ArrayList<>();
        final List<Map<String, Object>> axisReplays = new ArrayList<>();

        Session(MinecraftServer server, CompoundTag snapshot) {
            this.server = server;
            this.snapshot = snapshot;
            tag = "tldb.pilot." + snapshot.getUUID("session");
            report = folder(server).resolve(snapshot.getUUID("session") + ".jsonl");
        }

        ServerPlayer player() { return server.getPlayerList().getPlayer(snapshot.getUUID("owner")); }

        void record(String kind, Object details) throws IOException {
            var row = new LinkedHashMap<String, Object>();
            row.put("event", kind); row.put("test", test); row.put("attempt", attempt);
            row.put("tick", ticks); row.put("wall_ms", running ? (System.nanoTime() - started) / 1_000_000 : 0);
            row.put("details", details);
            Files.writeString(report, JSON.toJson(row) + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            com.mojang.logging.LogUtils.getLogger().info("[TLDB DWELLER PILOT] {}", JSON.toJson(row));
        }
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tldb").requires(s -> s.hasPermission(2))
                .then(Commands.literal("dev").then(Commands.literal("dweller_pilot")
                        .executes(c -> status(c.getSource()))
                        .then(Commands.literal("prepare").executes(c -> prepare(c.getSource())))
                        .then(Commands.literal("verify_posture").executes(c -> verifyPosture(c.getSource())))
                        .then(Commands.literal("start").then(Commands.argument("case", StringArgumentType.word())
                                .suggests((c, b) -> { CASES.forEach(b::suggest); return b.buildFuture(); })
                                .executes(c -> start(c.getSource(), StringArgumentType.getString(c, "case")))))
                        .then(Commands.literal("mark").then(Commands.argument("result", StringArgumentType.word())
                                .suggests((c, b) -> { List.of("PASS", "FAIL", "INCONCLUSIVE").forEach(b::suggest); return b.buildFuture(); })
                                .then(Commands.argument("reason", StringArgumentType.greedyString()).executes(c -> mark(c.getSource(),
                                        StringArgumentType.getString(c, "result"), StringArgumentType.getString(c, "reason"))))))
                        .then(Commands.literal("end").executes(c -> end(c.getSource())))
                        .then(Commands.literal("recover").executes(c -> recover(c.getSource()))))));
    }

    private static Path folder(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("data/tldb_dweller_pilot");
    }

    private static Path journal(MinecraftServer server) { return folder(server).resolve("pending.nbt"); }

    private static boolean testWorld(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("smoke_skel");
    }

    private static void save(MinecraftServer server, CompoundTag snapshot) throws IOException {
        Files.createDirectories(folder(server));
        Path pending = journal(server), temp = folder(server).resolve("pending.tmp");
        NbtIo.writeCompressed(snapshot, temp);
        try (var channel = FileChannel.open(temp, StandardOpenOption.WRITE)) { channel.force(true); }
        Files.move(temp, pending, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    private static BlockPos pos(int x, int y, int z) { return ORIGIN.offset(x, y, z); }

    private static List<BlockPos> positions() {
        var list = new ArrayList<BlockPos>();
        for (BlockPos p : BlockPos.betweenClosed(ORIGIN, ORIGIN.offset(SX - 1, SY - 1, SZ - 1))) list.add(p.immutable());
        return list;
    }

    private static int fail(CommandSourceStack source, String message) {
        source.sendFailure(Component.literal("[Dweller pilot] " + message));
        return 0;
    }

    private static void tell(CommandSourceStack source, String message) {
        source.sendSuccess(() -> Component.literal("[Dweller pilot] " + message), false);
    }

    private static boolean owner(CommandSourceStack source) {
        return active != null && active.server == source.getServer()
                && source.getEntity() instanceof ServerPlayer p && p.getUUID().equals(active.snapshot.getUUID("owner"));
    }

    private static boolean protectedCase(String test) {
        return test.equals("solid") || test.equals("iron_door_closed") || test.startsWith("iron_trapdoor_");
    }

    private static boolean empty(ServerPlayer player) {
        return player.getInventory().isEmpty() && player.containerMenu.getCarried().isEmpty();
    }

    private static int status(CommandSourceStack source) {
        tell(source, "Мир=" + source.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName()
                + "; recovery=" + Files.exists(journal(source.getServer())) + "; случаи=" + String.join(", ", CASES));
        if (active != null && active.server == source.getServer()) tell(source,
                "Случай=" + active.test + ", tick=" + active.ticks + ", running=" + active.running
                        + ", observed=" + active.observed + ", problem=" + active.problem + ", PASS=" + active.passes
                        + "; отчёт=" + active.report);
        return 1;
    }

    private static int prepare(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        if (!Dev.on(server) || !testWorld(server)) return fail(source, "Только smoke_skel с включённым tldb_testkit.");
        if (!(source.getEntity() instanceof ServerPlayer player) || player instanceof FakePlayer)
            return fail(source, "Нужен реальный подключённый игрок.");
        if (active != null || Files.exists(journal(server))) return fail(source, "Сессия или recovery уже существует: end/recover.");
        if (server.getPlayerList().getPlayerCount() != 1 || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL
                || player.level().dimension() != Level.OVERWORLD || player.isPassenger() || player.isSleeping()
                || !player.isAlive() || !player.getActiveEffects().isEmpty() || player.getHealth() < player.getMaxHealth()
                || !empty(player) || player.containerMenu != player.inventoryMenu || player.getTags().contains("tldb.visual_owner"))
            return fail(source, "Один игрок Survival в Overworld, полное HP, пустые инвентарь/броня/руки/курсор, без GUI/транспорта/сна/эффектов/другого теста.");
        ServerLevel level = server.overworld();
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL)
            return fail(source, "Мирная сложность не подходит; сложность не менялась.");
        if (!level.hasChunksAt(ORIGIN, ORIGIN.offset(SX - 1, SY - 1, SZ - 1)))
            return fail(source, "Участок не загружен. Используй существующий v11/prepare и подойди к полигону.");
        if (!level.getEntities(player, AREA.inflate(24), e -> true).isEmpty())
            return fail(source, "В 24 блоках от участка есть посторонние сущности; участок не менялся.");
        var cells = positions();
        byte[] blocks = new byte[cells.size()];
        for (int i = 0; i < cells.size(); i++) {
            BlockState b = level.getBlockState(cells.get(i));
            if (b.equals(Blocks.AIR.defaultBlockState())) blocks[i] = 0;
            else if (b.equals(Blocks.SMOOTH_STONE.defaultBlockState())) blocks[i] = 1;
            else return fail(source, "Существующая постройка/жидкость в " + cells.get(i).toShortString()
                    + ". Допустимы только air/smooth_stone, автоматической очистки нет.");
        }
        var snapshot = new CompoundTag();
        snapshot.putInt("format", 1); snapshot.putUUID("session", UUID.randomUUID()); snapshot.putUUID("owner", player.getUUID());
        snapshot.putInt("originX", ORIGIN.getX()); snapshot.putInt("originY", ORIGIN.getY()); snapshot.putInt("originZ", ORIGIN.getZ());
        snapshot.putByteArray("blocks", blocks);
        snapshot.putDouble("x", player.getX()); snapshot.putDouble("y", player.getY()); snapshot.putDouble("z", player.getZ());
        snapshot.putFloat("yaw", player.getYRot()); snapshot.putFloat("pitch", player.getXRot());
        snapshot.putFloat("health", player.getHealth()); snapshot.putFloat("absorption", player.getAbsorptionAmount());
        snapshot.putInt("fire", player.getRemainingFireTicks()); snapshot.putInt("air", player.getAirSupply());
        snapshot.putInt("freeze", player.getTicksFrozen()); snapshot.putFloat("fall", player.fallDistance);
        // No inventory copy: even a foreign /give during this fixture must never duplicate or delete items.
        snapshot.putInt("selected", player.getInventory().selected);
        snapshot.putInt("mode", player.gameMode.getGameModeForPlayer().getId());
        snapshot.putInt("xpLevel", player.experienceLevel); snapshot.putInt("xpTotal", player.totalExperience);
        snapshot.putFloat("xpProgress", player.experienceProgress);
        var food = new CompoundTag(); player.getFoodData().addAdditionalSaveData(food); snapshot.put("food", food);
        try {
            save(server, snapshot); // Durable recovery precedes the first block/player mutation.
            active = new Session(server, snapshot);
            active.record("prepare", Map.of("origin", ORIGIN.toShortString(), "size", List.of(SX, SY, SZ),
                    "window", WINDOW, "cases", CASES, "version", "1.43.17", "fixture", "controlled CHASE, damage abort",
                    "difficulty", level.getDifficulty().toString(), "daytime", level.getDayTime()));
            tell(source, "Снимок сохранён. Сначала start free; затем mark PASS/FAIL/INCONCLUSIVE <причина>. end восстанавливает участок.");
            return 1;
        } catch (Exception ex) { return error(source, ex); }
    }

    /** Native block-shape and injected-setter regressions inside the existing saved fixture. */
    private static int verifyPosture(CommandSourceStack source) {
        if (!owner(source) || active.running || active.observed || !Dev.on(source.getServer()))
            return fail(source, "Нужна подготовленная сессия без активной/неоценённой попытки.");
        Session s = active;
        CaveDwellerEntity mob = null;
        var results = new ArrayList<Map<String, Object>>();
        try {
            discardOwned(s);
            mob = (CaveDwellerEntity) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("cave_dweller:cave_dweller")).create(s.server.overworld());
            if (mob == null) throw new IOException("Missing test entity");
            mob.addTag(s.tag); mob.setNoAi(true);
            build(s.server.overworld(), "free");
            mob.moveTo(1206.5, 301, 1204.5, 0, 0);
            for (var state : List.of(pt.gif.cave_dweller.entity.MovementState.STANDING,
                    pt.gif.cave_dweller.entity.MovementState.CROUCHING, pt.gif.cave_dweller.entity.MovementState.CRAWLING)) {
                mob.setMovementState(state);
                var actual = mob.getDimensions(mob.getPose()); var predicted = DwellerPosture.dimensions(mob, state);
                postureCheck(results, actual.width() == predicted.width() && actual.height() == predicted.height(), "original dimensions " + state);
            }
            mob.setMovementState(pt.gif.cave_dweller.entity.MovementState.STANDING);
            for (String test : List.of("free", "crawl", "iron_door_open", "iron_door_closed", "solid",
                    "oak_trapdoor_closed", "iron_trapdoor_closed", "oak_trapdoor_open", "iron_trapdoor_open", "oak_gate_closed")) {
                build(s.server.overworld(), test);
                mob.moveTo(1207.5, 301, 1204.5, 0, 0);
                mob.setMovementState(test.contains("trapdoor") ? pt.gif.cave_dweller.entity.MovementState.CRAWLING
                        : pt.gif.cave_dweller.entity.MovementState.STANDING);
                boolean blocked = test.equals("solid") || test.equals("iron_door_closed") || test.endsWith("trapdoor_open");
                int nextX = test.equals("crawl") ? 1208 : 1209;
                int nextY = test.equals("oak_gate_closed") ? 302 : 301;
                var path = posturePath(1207, 301, nextX, nextY);
                var choice = DwellerPosture.choose(mob, path);
                var expected = test.equals("free") ? pt.gif.cave_dweller.entity.MovementState.STANDING
                        : test.equals("iron_door_open") ? pt.gif.cave_dweller.entity.MovementState.CROUCHING
                        : pt.gif.cave_dweller.entity.MovementState.CRAWLING;
                postureCheck(results, choice.forwardClear() == !blocked && (blocked || choice.state() == expected),
                        "native shape choice " + test + " = " + choice);
            }
            build(s.server.overworld(), "crawl");
            mob.moveTo(1209.5, 301, 1204.5, 0, 0);
            mob.setMovementState(pt.gif.cave_dweller.entity.MovementState.CRAWLING);
            new pt.gif.cave_dweller.entity.goals.CaveDwellerChaseGoal(mob, true).stop();
            postureCheck(results, mob.getMovementState() == pt.gif.cave_dweller.entity.MovementState.CRAWLING
                    && !s.server.overworld().getBlockCollisions(mob, mob.getBoundingBox()).iterator().hasNext(), "stop growth blocked, full bbox clear");
            mob.tick();
            postureCheck(results, mob.getNavigation().getPath() == null
                    && mob.getMovementState() == pt.gif.cave_dweller.entity.MovementState.CRAWLING, "null-path reset remains safe under roof");
            mob.moveTo(1206.5, 301, 1204.5, 0, 0); mob.tick();
            postureCheck(results, mob.getMovementState() == pt.gif.cave_dweller.entity.MovementState.STANDING, "deferred reset grows after leaving roof without path");
            mob.setMovementState(pt.gif.cave_dweller.entity.MovementState.CRAWLING);
            mob.moveTo(1207.8, 301, 1204.5, 0, 0);
            mob.setMovementState(pt.gif.cave_dweller.entity.MovementState.STANDING);
            postureCheck(results, mob.getMovementState() == pt.gif.cave_dweller.entity.MovementState.CRAWLING, "growth guard includes neighboring roof outside feet cell");
            mob.setMovementState(pt.gif.cave_dweller.entity.MovementState.CRAWLING); // Supersede the blocked request.
            mob.moveTo(1206.5, 301, 1204.5, 0, 0); mob.tick();
            postureCheck(results, mob.getMovementState() == pt.gif.cave_dweller.entity.MovementState.CRAWLING, "new explicit posture supersedes pending growth");
            mob.setSpotted(true); mob.setAggressive(true);
            mob.getNavigation().moveTo(posturePath(1207, 301, 1208, 301), 1);
            mob.tick();
            postureCheck(results, !mob.spotted(), "upstream SPOTTED_ACCESSOR logic retained");
            mob.getNavigation().stop();
            int failures = (int) results.stream().filter(r -> Boolean.FALSE.equals(r.get("pass"))).count();
            var receipt = Map.of("checks", results.size(), "failures", failures, "results", results);
            Files.writeString(folder(s.server).resolve("posture-checks-" + s.snapshot.getUUID("session") + ".json"), JSON.toJson(receipt), StandardCharsets.UTF_8);
            com.mojang.logging.LogUtils.getLogger().info("[TLDB DWELLER POSTURE CHECKS] {}", JSON.toJson(receipt));
            tell(source, "POSTURE CHECKS COMPLETE checks=" + results.size() + " failures=" + failures);
            return failures == 0 ? 1 : 0;
        } catch (Exception ex) { return error(source, ex); }
        finally {
            if (mob != null) mob.discard();
            if (active == s) build(s.server.overworld(), "free");
        }
    }

    private static net.minecraft.world.level.pathfinder.Path posturePath(int ax, int ay, int bx, int by) {
        var path = new net.minecraft.world.level.pathfinder.Path(List.of(
                new net.minecraft.world.level.pathfinder.Node(ax, ay, 1204),
                new net.minecraft.world.level.pathfinder.Node(bx, by, 1204)), new BlockPos(bx, by, 1204), true);
        path.setNextNodeIndex(1);
        return path;
    }

    private static void postureCheck(List<Map<String, Object>> results, boolean pass, String name) {
        results.add(Map.of("pass", pass, "name", name));
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) { level.setBlock(pos(x, y, z), state, 2); }

    private static void build(ServerLevel level, String test) {
        for (BlockPos p : positions()) level.setBlock(p, Blocks.OBSIDIAN.defaultBlockState(), 2);
        for (int x = 1; x < SX - 1; x++) for (int y = 1; y <= 5; y++) set(level, x, y, 4, Blocks.AIR.defaultBlockState());
        if (test.equals("free")) return;
        if (test.equals("crawl") || test.contains("trapdoor"))
            for (int x = 8; x <= 10; x++) for (int y = 2; y <= 5; y++) set(level, x, y, 4, Blocks.OBSIDIAN.defaultBlockState());
        if (test.equals("crawl")) return;
        if (test.equals("solid")) {
            for (int y = 1; y <= 5; y++) set(level, 9, y, 4, Blocks.OBSIDIAN.defaultBlockState());
            return;
        }
        boolean open = test.endsWith("_open");
        if (test.contains("door") && !test.contains("trapdoor") || test.equals("bypass")) {
            BlockState door = (test.startsWith("oak") ? Blocks.OAK_DOOR : Blocks.IRON_DOOR).defaultBlockState()
                    .setValue(DoorBlock.OPEN, open).setValue(DoorBlock.FACING, net.minecraft.core.Direction.EAST);
            set(level, 9, 1, 4, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            set(level, 9, 2, 4, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
            for (int y = 3; y <= 5; y++) set(level, 9, y, 4, Blocks.OBSIDIAN.defaultBlockState());
        } else if (test.contains("gate")) {
            set(level, 9, 1, 4, Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.OPEN, open)
                    .setValue(FenceGateBlock.FACING, net.minecraft.core.Direction.EAST));
            for (int y = 3; y <= 5; y++) set(level, 9, y, 4, Blocks.OBSIDIAN.defaultBlockState());
        } else if (test.contains("trapdoor")) {
            set(level, 9, 1, 4, (test.startsWith("oak") ? Blocks.OAK_TRAPDOOR : Blocks.IRON_TRAPDOOR).defaultBlockState()
                    .setValue(TrapDoorBlock.OPEN, open).setValue(TrapDoorBlock.HALF, Half.TOP)
                    .setValue(TrapDoorBlock.FACING, net.minecraft.core.Direction.EAST));
        }
        if (test.equals("bypass"))
            for (int x = 7; x <= 11; x++) for (int y = 1; y <= 5; y++) set(level, x, y, 3, Blocks.AIR.defaultBlockState());
    }

    private static int start(CommandSourceStack source, String test) {
        if (!owner(source) || !Dev.on(source.getServer())) return fail(source, "Сначала prepare от владельца.");
        Session s = active;
        if (!CASES.contains(test)) return fail(source, "Неизвестный случай.");
        if (s.running || s.observed) return fail(source, "Дождись наблюдения и запиши mark; либо end.");
        if (!test.equals("free") && s.passes.getOrDefault("free", 0) == 0) return fail(source, "Сначала корректный PASS свободного контроля.");
        if (test.contains("trapdoor") && s.passes.getOrDefault("crawl", 0) == 0) return fail(source, "Сначала PASS низкого свободного прохода: start crawl.");
        ServerPlayer player = s.player();
        if (s.server.getPlayerList().getPlayerCount() != 1 || !player.isAlive() || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL
                || !empty(player) || !player.getActiveEffects().isEmpty())
            return fail(source, "Нужен один живой игрок Survival без эффектов, инвентарь/броня/курсор пусты.");
        try {
            discardOwned(s);
            build(s.server.overworld(), test);
            player.teleportTo(s.server.overworld(), ORIGIN.getX() + 14.5, ORIGIN.getY() + 1, ORIGIN.getZ() + 4.5, 90, 0);
            Entity entity = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("cave_dweller:cave_dweller")).create(s.server.overworld());
            if (!(entity instanceof CaveDwellerEntity mob)) throw new IOException("Cave Dweller entity type missing");
            s.mob = mob; mob.addTag(s.tag); mob.setPersistenceRequired();
            mob.moveTo(ORIGIN.getX() + 3.5, ORIGIN.getY() + 1, ORIGIN.getZ() + 4.5, -90, 0);
            mob.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
            if (s.server.overworld().getBlockCollisions(mob, mob.getBoundingBox().deflate(0.002)).iterator().hasNext())
                throw new IOException("Fixture spawn intersects blocks; geometry must be corrected before trials");
            s.snapshot.putUUID("mob", mob.getUUID()); save(s.server, s.snapshot);
            if (!s.server.overworld().addFreshEntity(mob)) throw new IOException("Mob join rejected");
            mob.currentRoll = Roll.CHASE; mob.setFleeing(false); mob.setTarget(player);
            s.test = test; s.ticks = 0; s.started = System.nanoTime(); s.running = true;
            s.observed = false; s.crossed = false; s.fled = false; s.problem = ""; s.outcome = ""; s.attempt++;
            s.previous = mob.position();
            s.previousBox = mob.getBoundingBox(); s.shapeChanges.clear();
            s.previousOnGround = mob.onGround(); s.axisReplays.clear();
            s.breakPos = null; s.breakTick = -1; s.dropClaimed = false;
            var cells = positions(); s.baseline = new BlockState[cells.size()];
            for (int i = 0; i < cells.size(); i++) s.baseline[i] = s.server.overworld().getBlockState(cells.get(i));
            s.record("start", Map.of("player", player.getUUID().toString(), "mob", mob.getUUID().toString(),
                    "barrier", s.server.overworld().getBlockState(pos(9, 1, 4)).toString(),
                    "expectation", protectedCase(test) ? "intact protection with FLEE, or verified collision-free passage" : "passage",
                    "note", "one-time CHASE assignment; no forced target maintenance; observation is not PASS"));
            tell(source, test + ": начато, до 600 тиков. Стой на месте; end прерывает и восстанавливает.");
            return 1;
        } catch (Exception ex) { return error(source, ex); }
    }

    private static List<Map<String, Object>> changes(Session s) {
        var result = new ArrayList<Map<String, Object>>(); var cells = positions();
        for (int i = 0; i < cells.size(); i++) {
            BlockState now = s.server.overworld().getBlockState(cells.get(i)), before = s.baseline[i];
            if (!before.equals(now)) {
                result.add(Map.of("pos", cells.get(i).toShortString(), "before", before.toString(), "after", now.toString()));
                if ((before.is(Blocks.OBSIDIAN) || before.is(Blocks.IRON_DOOR) || before.is(Blocks.IRON_TRAPDOOR))
                        && !now.is(before.getBlock())) s.problem = "protected block destroyed";
            }
        }
        return result;
    }

    private static void observe(Session s, String reason) throws IOException {
        var changed = changes(s);
        s.record("observed", Map.of("reason", reason, "problem", s.problem, "crossed", s.crossed,
                "fled", s.fled, "changes", changed, "collision_checked", true, "entity_tick", s.mob.tickCount,
                "shape_changes", s.shapeChanges, "result", "UNASSESSED", "pose",
                Map.of("position", List.of(s.mob.getX(), s.mob.getY(), s.mob.getZ()),
                        "bounds", List.of(s.mob.getBoundingBox().getXsize(), s.mob.getBoundingBox().getYsize(), s.mob.getBoundingBox().getZsize()),
                        "on_ground", s.mob.onGround(), "step_limit", s.mob.maxUpStep(), "native_axis_replay", s.axisReplays)));
        s.running = false; s.observed = true;
        discardOwned(s);
        if (s.player() != null) s.player().sendSystemMessage(Component.literal("[Dweller pilot] " + s.test
                + ": наблюдение завершено (" + reason + "), crossed=" + s.crossed + ", problem=" + s.problem
                + ". Запиши mark PASS/FAIL/INCONCLUSIVE <причина>."));
    }

    private static boolean crossedCollision(Session s) {
        var movement = s.mob.position().subtract(s.previous);
        AABB current = s.mob.getBoundingBox(), before = s.previousBox;
        s.collisionCause = "movement intersected block collision";
        if (Math.abs(current.getYsize() - before.getYsize()) > 0.001 || Math.abs(current.getXsize() - before.getXsize()) > 0.001)
            s.shapeChanges.add(Map.of("entity_tick", s.mob.tickCount, "x", s.mob.getX(), "y", s.mob.getY(), "z", s.mob.getZ(),
                    "before", List.of(before.getXsize(), before.getYsize(), before.getZsize()),
                    "after", List.of(current.getXsize(), current.getYsize(), current.getZsize())));
        // Min-body is for retrospective motion ONLY. Never hide an actual endpoint overlap.
        if (s.server.overworld().getBlockCollisions(s.mob, current.deflate(0.002)).iterator().hasNext()) {
            s.collisionCause = "current full bbox overlaps block; pose investigation required";
            return true;
        }
        // A standing box must not be projected BACKWARDS through a tunnel exited while crawling.
        // This flat fixture checks the common body volume during a pose transition. The actual
        // current box is still checked against the test barrier, and solid crossing always fails.
        double width = Math.min(current.getXsize(), before.getXsize());
        double height = Math.min(current.getYsize(), before.getYsize());
        double depth = Math.min(current.getZsize(), before.getZsize());
        var core = new AABB(s.mob.getX() - width / 2, current.minY, s.mob.getZ() - depth / 2,
                s.mob.getX() + width / 2, current.minY + height, s.mob.getZ() + depth / 2);
        if (!s.test.equals("free") && !s.test.equals("crawl")) for (int y = 1; y <= 2; y++) {
            BlockPos barrier = pos(9, y, 4);
            for (AABB part : s.server.overworld().getBlockState(barrier).getCollisionShape(s.server.overworld(), barrier).toAabbs())
                if (part.move(barrier).intersects(current.deflate(0.002))) return true;
        }
        int steps = Math.max(1, (int) Math.ceil(movement.length() / 0.05));
        if (steps > 200) return true; // A teleport cannot establish an ordinary navigation PASS.
        for (int i = 0; i <= steps; i++) {
            var box = core.move(movement.scale(-(1 - (double) i / steps))).deflate(0.002);
            if (s.server.overworld().getBlockCollisions(s.mob, box).iterator().hasNext()) {
                if (!nativeGateStep(s, core, movement)) return true;
                break;
            }
        }
        s.previous = s.mob.position();
        s.previousBox = current;
        s.previousOnGround = s.mob.onGround();
        return false;
    }

    /** MC resolves Y then horizontal axes, not the straight diagonal used by the conservative probe.
     * Only replay an observed grounded step onto THIS closed gate; never search arbitrary routes. */
    private static boolean nativeGateStep(Session s, AABB currentCore, net.minecraft.world.phys.Vec3 delta) {
        if (!s.test.equals("oak_gate_closed") || delta.y <= 0) return false;
        double epsilon = 0.00001, limit = s.mob.maxUpStep();
        var row = new LinkedHashMap<String, Object>(); s.axisReplays.add(row);
        row.put("entity_tick", s.mob.tickCount); row.put("previous_on_ground", s.previousOnGround);
        row.put("step_limit", limit); row.put("delta", List.of(delta.x, delta.y, delta.z)); row.put("accepted", false);
        if (!s.previousOnGround || delta.y > limit + epsilon) { row.put("reason", "ground/step limit"); return false; }
        BlockPos p = pos(9, 1, 4); BlockState gate = s.server.overworld().getBlockState(p);
        if (!gate.is(Blocks.OAK_FENCE_GATE) || gate.getValue(FenceGateBlock.OPEN)) { row.put("reason", "gate not closed"); return false; }
        double top = p.getY() + gate.getCollisionShape(s.server.overworld(), p).max(net.minecraft.core.Direction.Axis.Y);
        row.put("support_top", top);
        if (Math.abs(s.mob.getBoundingBox().minY - top) > epsilon) { row.put("reason", "not on gate top"); return false; }
        AABB previousCore = currentCore.move(delta.scale(-1));
        var horizontal = Entity.collideBoundingBox(s.mob, new net.minecraft.world.phys.Vec3(delta.x, 0, delta.z),
                previousCore, s.server.overworld(), List.of());
        row.put("horizontal_resolved", List.of(horizontal.x, horizontal.y, horizontal.z));
        if (horizontal.x * horizontal.x + horizontal.z * horizontal.z >= delta.x * delta.x + delta.z * delta.z - epsilon) {
            row.put("reason", "horizontal movement not blocked"); return false;
        }
        var resolved = Entity.collideBoundingBox(s.mob, delta, previousCore, s.server.overworld(), List.of());
        row.put("resolved", List.of(resolved.x, resolved.y, resolved.z));
        boolean accepted = resolved.distanceToSqr(delta) <= epsilon * epsilon;
        row.put("accepted", accepted); row.put("reason", accepted ? "native Y-first gate step" : "native delta mismatch");
        return accepted;
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        Session s = active;
        if (s == null || s.server != event.getServer() || !s.running) return;
        if (!s.traceFailure.isEmpty()) { abort(s.server); return; }
        try {
            s.ticks++;
            ServerPlayer player = s.player();
            if (!Dev.on(s.server) || player == null || s.server.getPlayerList().getPlayerCount() != 1
                    || !player.isAlive() || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL
                    || !player.level().dimension().equals(Level.OVERWORLD) || !AREA.contains(player.position()) || !empty(player)) {
                s.problem = "conditions lost"; observe(s, "INCONCLUSIVE: player/dev conditions lost"); return;
            }
            if (player.position().distanceToSqr(new net.minecraft.world.phys.Vec3(ORIGIN.getX() + 14.5,
                    ORIGIN.getY() + 1, ORIGIN.getZ() + 4.5)) > 0.35 * 0.35) {
                s.problem = "player moved from fixed position"; observe(s, "INCONCLUSIVE: player moved"); return;
            }
            if (!s.mob.isAlive() || s.mob.isRemoved()) {
                if (!s.fled) s.problem = "mob disappeared without observed FLEE";
                observe(s, "mob removed; assess FLEE separately"); return;
            }
            if (!AREA.contains(s.mob.position())) { s.problem = "mob left arena"; observe(s, s.problem); return; }
            if (crossedCollision(s)) {
                s.problem = s.collisionCause;
                observe(s, s.problem.startsWith("current full") ? "INCONCLUSIVE: current pose overlap" : "FAIL: collision crossing");
                return;
            }
            if (s.mob.currentRoll == Roll.FLEE && s.mob.getTags().contains("tldb.bp_fleeing")) s.fled = true;
            if ((s.mob.getTarget() != player || s.mob.currentRoll != Roll.CHASE) && !(protectedCase(s.test) && s.fled)) {
                s.problem = "target/CHASE lost"; observe(s, "INCONCLUSIVE: target/CHASE lost"); return;
            }
            // Brain updates the diagnostic on the ENTITY clock, not this session/server clock.
            if (s.mob.tickCount >= 20 && !s.mob.getTags().contains("tldb.has_target") && !s.fled) {
                s.problem = "target diagnostic absent"; observe(s, s.problem); return;
            }
            if (s.mob.getTags().contains("tldb.ward1") || s.mob.getTags().contains("tldb.ward2")) {
                s.problem = "ward present"; observe(s, "INCONCLUSIVE: ward present"); return;
            }
            if (s.ticks == 1 || s.ticks % 20 == 0) {
                if (!s.server.overworld().getEntities(player, AREA.inflate(12), e -> !e.getTags().contains(s.tag)).isEmpty()) {
                    s.problem = "foreign entity near arena"; observe(s, "INCONCLUSIVE: foreign entity"); return;
                }
                var changed = changes(s);
                s.record("sample", Map.of("x", s.mob.getX(), "y", s.mob.getY(), "z", s.mob.getZ(),
                        "roll", s.mob.currentRoll.toString(), "tags", s.mob.getTags(), "target", s.mob.getTarget() == player,
                        "offhand", s.mob.getOffhandItem().toString(), "changes", changed, "entity_tick", s.mob.tickCount,
                        "bounds", List.of(s.mob.getBoundingBox().getXsize(), s.mob.getBoundingBox().getYsize(), s.mob.getBoundingBox().getZsize())));
                if (!s.problem.isEmpty()) { observe(s, s.problem); return; }
                if (!s.mob.getOffhandItem().is(net.minecraft.world.item.Items.IRON_PICKAXE) && !s.fled) {
                    s.problem = "pickaxe absent"; observe(s, "INCONCLUSIVE: pickaxe absent"); return;
                }
            }
            s.crossed = s.mob.getX() >= ORIGIN.getX() + 11.5;
            if (s.crossed && s.test.equals("solid")) { s.problem = "solid control crossed"; observe(s, "FAIL: solid control crossed"); return; }
            if (s.crossed || s.ticks >= WINDOW) observe(s, s.crossed ? "control line crossed" : "600 ticks elapsed");
        } catch (Exception ex) {
            com.mojang.logging.LogUtils.getLogger().error("[TLDB DWELLER PILOT] observation failed, restoring", ex);
            abort(s.server);
        }
    }

    private static int mark(CommandSourceStack source, String result, String reason) {
        if (!owner(source) || !active.observed) return fail(source, "Нет завершённого наблюдения владельца.");
        if (!List.of("PASS", "FAIL", "INCONCLUSIVE").contains(result)) return fail(source, "Результат: PASS/FAIL/INCONCLUSIVE.");
        Session s = active;
        if (result.equals("PASS") && (!s.problem.isEmpty() || (s.test.equals("solid") && s.crossed)
                || (!s.crossed && !(protectedCase(s.test) && s.fled))))
            return fail(source, "PASS запрещён: нет прохода/ожидаемого FLEE или нарушены условия. Разбери отчёт.");
        try {
            s.outcome = result;
            s.record("verdict", Map.of("result", result, "reason", reason));
            if (result.equals("PASS")) s.passes.merge(s.test, 1, Integer::sum);
            s.observed = false;
            tell(source, "Записано " + result + "; " + s.test + " PASS=" + s.passes.getOrDefault(s.test, 0));
            return 1;
        } catch (Exception ex) { return error(source, ex); }
    }

    @SubscribeEvent
    public static void drops(BlockDropsEvent event) {
        Session s = active;
        if (s != null && s.running && event.getLevel() == s.server.overworld()
                && (event.getBreaker() == s.mob || frameBarrier(s, event.getPos(), event.getState()))) {
            if (event.getBreaker() == s.mob) rememberBreak(s, event.getPos(), event.getState());
            for (var item : event.getDrops()) item.addTag(s.tag);
            if (event.getBreaker() != null && event.getBreaker() != s.mob) s.problem = "foreign breaker on fixture block";
            // These event resources belong to our exact placed block, including vanilla door cascades.
            // They are NOT the separate EAI getDrops()/new ItemEntity channel's one-stack budget.
            Dev.log(s.server, "[TLDB DWELLER PILOT] block drops session={} block={} breaker={} count={} directClaimed={}",
                    s.tag, event.getPos(), event.getBreaker(), event.getDrops().size(), s.dropClaimed);
        }
    }

    private static boolean frameBarrier(Session s, BlockPos p, BlockState state) {
        if (s.test == null || !s.test.startsWith("oak_") || p.getX() != ORIGIN.getX() + 9 || p.getZ() != ORIGIN.getZ() + 4) return false;
        var block = s.test.startsWith("oak_door_") ? Blocks.OAK_DOOR
                : s.test.startsWith("oak_gate_") ? Blocks.OAK_FENCE_GATE : Blocks.OAK_TRAPDOOR;
        return state.is(block) && (p.getY() == ORIGIN.getY() + 1 || block == Blocks.OAK_DOOR && p.getY() == ORIGIN.getY() + 2);
    }

    private static void rememberBreak(Session s, BlockPos p, BlockState state) {
        if (!frameBarrier(s, p, state)) return;
        if (s.breakTick == s.server.getTickCount() && p.equals(s.breakPos)) return;
        s.breakPos = p.immutable(); s.breakTick = s.server.getTickCount();
        s.breakItem = state.getBlock().asItem(); s.dropClaimed = false;
        Dev.log(s.server, "[TLDB DWELLER PILOT] break marker session={} block={} item={} tick={}", s.tag, p, s.breakItem, s.breakTick);
    }

    @SubscribeEvent
    public static void minerBreak(LivingDestroyBlockEvent event) {
        Session s = active;
        if (s != null && s.running && event.getEntity() == s.mob) rememberBreak(s, event.getPos(), event.getState());
    }

    private static void attributeMinerDrop(Session s, net.minecraft.world.entity.item.ItemEntity item) {
        if (s.breakPos == null || s.dropClaimed || s.breakTick != s.server.getTickCount()
                || !item.getItem().is(s.breakItem) || item.getItem().getCount() != 1) return;
        if (s.server.overworld().getBlockState(s.breakPos).getBlock().asItem() == s.breakItem) return;
        // EAI calls getDrops and creates ItemEntity synchronously at the mined block centre.
        // Allow the other half of the SAME door; never claim arbitrary nearby items.
        double yRange = s.breakItem == net.minecraft.world.item.Items.OAK_DOOR ? 1.01 : 0.51;
        if (Math.abs(item.getX() - (s.breakPos.getX() + 0.5)) <= 0.51
                && Math.abs(item.getZ() - (s.breakPos.getZ() + 0.5)) <= 0.51
                && Math.abs(item.getY() - (s.breakPos.getY() + 0.5)) <= yRange) {
            item.addTag(s.tag); s.dropClaimed = true;
            Dev.log(s.server, "[TLDB DWELLER PILOT] causal EAI drop session={} block={} item={} uuid={} tick={}",
                    s.tag, s.breakPos, item.getItem(), item.getUUID(), s.breakTick);
        }
    }

    @SubscribeEvent
    public static void damage(LivingIncomingDamageEvent event) {
        Session s = active;
        if (s == null || event.getEntity() != s.player()) return;
        // Preserve Survival targeting; abort on damage instead of changing abilities/invulnerability.
        event.setCanceled(true);
        try {
            if (s.running) { s.problem = "damage attempt: " + event.getSource().getMsgId(); observe(s, "INCONCLUSIVE: damage abort"); }
        } catch (IOException ex) { abort(s.server); }
    }

    private static boolean fixturePlayer(Entity entity) { return active != null && entity == active.player(); }

    @SubscribeEvent
    public static void pickup(ItemEntityPickupEvent.Pre event) {
        if (fixturePlayer(event.getPlayer())) event.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
    }

    // NeoForge 21.1 rejects subscription to abstract PlayerInteractEvent itself.
    private static void preventInteract(PlayerInteractEvent event) {
        if (fixturePlayer(event.getEntity())) ((net.neoforged.bus.api.ICancellableEvent) event).setCanceled(true);
    }

    @SubscribeEvent
    public static void rightBlock(PlayerInteractEvent.RightClickBlock event) { preventInteract(event); }
    @SubscribeEvent
    public static void rightItem(PlayerInteractEvent.RightClickItem event) { preventInteract(event); }
    @SubscribeEvent
    public static void leftBlock(PlayerInteractEvent.LeftClickBlock event) { preventInteract(event); }
    @SubscribeEvent
    public static void interactEntity(PlayerInteractEvent.EntityInteract event) { preventInteract(event); }
    @SubscribeEvent
    public static void interactSpecific(PlayerInteractEvent.EntityInteractSpecific event) { preventInteract(event); }

    @SubscribeEvent
    public static void attack(AttackEntityEvent event) { if (fixturePlayer(event.getEntity())) event.setCanceled(true); }

    @SubscribeEvent
    public static void breakBlock(BlockEvent.BreakEvent event) { if (fixturePlayer(event.getPlayer())) event.setCanceled(true); }

    @SubscribeEvent
    public static void lateEntity(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            Set<String> tags = retired.get(level.getServer());
            if (tags != null && event.getEntity().getTags().stream().anyMatch(tags::contains)) event.setCanceled(true);
            Session s = active;
            if (!event.isCanceled() && s != null && s.running && level == s.server.overworld()
                    && event.getEntity() instanceof net.minecraft.world.entity.item.ItemEntity item && !item.getTags().contains(s.tag)) {
                if (AREA.contains(item.position())) Dev.log(s.server,
                        "[TLDB DWELLER PILOT] item join session={} item={} xyz={} marker={} markerTick={} tick={} directClaimed={}",
                        s.tag, item.getItem(), item.position(), s.breakPos, s.breakTick, s.server.getTickCount(), s.dropClaimed);
                attributeMinerDrop(s, item);
            }
        }
    }

    private static void discardOwned(Session s) {
        var owned = new ArrayList<Entity>();
        for (Entity e : s.server.overworld().getAllEntities()) if (e.getTags().contains(s.tag)) owned.add(e);
        owned.forEach(Entity::discard);
    }

    private static boolean restore(MinecraftServer server) throws IOException {
        if (!testWorld(server) || !Files.exists(journal(server))) return false;
        CompoundTag snapshot = NbtIo.readCompressed(journal(server), NbtAccounter.create(4 * 1024 * 1024));
        byte[] blocks = snapshot.getByteArray("blocks");
        if (snapshot.getInt("format") != 1 || blocks.length != SX * SY * SZ || !snapshot.hasUUID("owner") || !snapshot.hasUUID("session")
                || snapshot.getInt("originX") != ORIGIN.getX() || snapshot.getInt("originY") != ORIGIN.getY() || snapshot.getInt("originZ") != ORIGIN.getZ())
            throw new IOException("Unrecognised recovery snapshot; retained");
        for (byte b : blocks) if (b != 0 && b != 1) throw new IOException("Invalid block snapshot; retained");
        Session s = new Session(server, snapshot);
        retired.computeIfAbsent(server, ignored -> new HashSet<>()).add(s.tag);
        ServerLevel level = server.overworld();
        // Only these previously snapshotted chunks; no clone area, global entity deletion or gamerule changes.
        for (int x = ORIGIN.getX() >> 4; x <= (ORIGIN.getX() + SX - 1) >> 4; x++)
            for (int z = ORIGIN.getZ() >> 4; z <= (ORIGIN.getZ() + SZ - 1) >> 4; z++) level.getChunk(x, z);
        discardOwned(s);
        ServerPlayer player = server.getPlayerList().getPlayer(snapshot.getUUID("owner"));
        if (player != null) {
            player.teleportTo(level, snapshot.getDouble("x"), snapshot.getDouble("y"), snapshot.getDouble("z"),
                    snapshot.getFloat("yaw"), snapshot.getFloat("pitch"));
            player.setGameMode(GameType.byId(snapshot.getInt("mode")));
            player.getInventory().selected = snapshot.getInt("selected");
            player.removeAllEffects(); player.setHealth(snapshot.getFloat("health")); player.setAbsorptionAmount(snapshot.getFloat("absorption"));
            player.getFoodData().readAdditionalSaveData(snapshot.getCompound("food"));
            player.setRemainingFireTicks(snapshot.getInt("fire")); player.setAirSupply(snapshot.getInt("air"));
            player.setTicksFrozen(snapshot.getInt("freeze")); player.fallDistance = snapshot.getFloat("fall");
            player.experienceLevel = snapshot.getInt("xpLevel"); player.totalExperience = snapshot.getInt("xpTotal");
            player.experienceProgress = snapshot.getFloat("xpProgress");
        }
        var cells = positions();
        if (!snapshot.getBoolean("blocksRestored")) {
            for (int i = 0; i < cells.size(); i++) level.setBlock(cells.get(i),
                    (blocks[i] == 0 ? Blocks.AIR : Blocks.SMOOTH_STONE).defaultBlockState(), 2);
            for (int i = 0; i < cells.size(); i++) if (!level.getBlockState(cells.get(i)).is(blocks[i] == 0 ? Blocks.AIR : Blocks.SMOOTH_STONE))
                throw new IOException("Block restore verification failed; journal retained");
            level.getChunkSource().save(true);
            snapshot.putBoolean("blocksRestored", true);
            save(server, snapshot); // Offline recovery must not overwrite later builds on a second login.
        }
        server.getPlayerList().saveAll();
        boolean playerRestored = player != null && empty(player) && player.gameMode.getGameModeForPlayer() == GameType.SURVIVAL;
        s.record("restore", Map.of("blocks", cells.size(), "player_restored", playerRestored,
                "pending", player == null, "late_entity_guard", true, "inventory_empty", player != null && empty(player),
                "note", "no inventory copy/deletion; foreign inventory mutations require investigation"));
        if (player != null) {
            Files.move(journal(server), folder(server).resolve(snapshot.getUUID("session") + ".restored.nbt"),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            player.sendSystemMessage(Component.literal("[Dweller pilot] Участок восстановлен; состояние игрока "
                    + (playerRestored ? "восстановлено" : "НЕ ПОЛНОСТЬЮ восстановлено: сторонние предметы сохранены") + ". Отчёт: " + s.report));
        }
        return playerRestored;
    }

    private static int end(CommandSourceStack source) {
        if (!owner(source)) return fail(source, "end доступен владельцу; для отложенного восстановления используй recover.");
        try {
            if (active.running) { active.problem = "operator abort"; observe(active, "INCONCLUSIVE: operator abort"); }
            if (active.observed) active.record("verdict", Map.of("result", "INCONCLUSIVE", "reason", "ended before assessment"));
            active = null;
            return restore(source.getServer()) ? 1 : 0;
        } catch (Exception ex) { return error(source, ex); }
    }

    private static int recover(CommandSourceStack source) {
        if (active != null) return fail(source, "Активная сессия: сначала end от владельца.");
        try { return restore(source.getServer()) ? 1 : fail(source, "Нет recovery либо владелец ещё не подключён; журнал сохранён."); }
        catch (Exception ex) { return error(source, ex); }
    }

    private static int error(CommandSourceStack source, Exception ex) {
        com.mojang.logging.LogUtils.getLogger().error("[TLDB DWELLER PILOT] recovery retained", ex);
        abort(source.getServer());
        return fail(source, "Ошибка: " + ex.getMessage() + ". Проверь журнал; новая сессия запрещена до recovery.");
    }

    private static void abort(MinecraftServer server) {
        active = null;
        try { restore(server); }
        catch (Exception ex) { com.mojang.logging.LogUtils.getLogger().error("[TLDB DWELLER PILOT] restore failed; pending.nbt retained", ex); }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (active != null && active.server == player.server) { abort(player.server); return; }
        if (Files.exists(journal(player.server))) abort(player.server);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && active != null && active.server == player.server) abort(player.server);
    }

    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        if (testWorld(event.getServer()) && Files.isDirectory(folder(event.getServer()))) {
            try (var files = Files.list(folder(event.getServer()))) {
                var tags = retired.computeIfAbsent(event.getServer(), ignored -> new HashSet<>());
                files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".restored.nbt")).forEach(n -> {
                    try { tags.add("tldb.pilot." + UUID.fromString(n.substring(0, n.length() - ".restored.nbt".length()))); }
                    catch (IllegalArgumentException ignored) { /* Unrelated files are not cleanup authority. */ }
                });
            } catch (IOException ex) { com.mojang.logging.LogUtils.getLogger().error("[TLDB DWELLER PILOT] retired-session scan failed", ex); }
        }
        Set<String> tags = retired.get(event.getServer());
        if (tags != null) {
            var loaded = new ArrayList<Entity>();
            for (Entity e : event.getServer().overworld().getAllEntities())
                if (e.getTags().stream().anyMatch(tags::contains)) loaded.add(e);
            loaded.forEach(Entity::discard);
        }
        if (testWorld(event.getServer()) && Files.exists(journal(event.getServer()))) abort(event.getServer());
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        if (active != null && active.server == event.getServer()) abort(event.getServer());
    }
}
