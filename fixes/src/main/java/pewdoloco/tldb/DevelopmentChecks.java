package pewdoloco.tldb;

import com.mojang.authlib.GameProfile;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class DevelopmentChecks {
    private static CommandSourceStack terrainSource;
    private static final List<Integer> HEIGHTS = new ArrayList<>();
    private static UUID endermanReturn;
    private static net.minecraft.server.MinecraftServer endermanServer;
    private static int endermanReturnAt;

    private DevelopmentChecks() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tldb").requires(source -> source.hasPermission(2))
                .then(Commands.literal("depth")
                        .then(Commands.literal("init").executes(context -> {
                            if (context.getSource().getEntity() instanceof LivingEntity mob) return MountainDepth.initialize(mob);
                            return 0;
                        }))
                        .then(Commands.literal("inspect").executes(context -> {
                            var source = context.getSource();
                            var pos = BlockPos.containing(source.getPosition());
                            var zone = MountainDepth.zone(source.getLevel(), pos);
                            report(source, "Глубина " + pos.toShortString() + ": ступень " + zone.tier()
                                    + ", покрытие " + zone.cover() + ", горный массив " + zone.mountain()
                                    + ", структура " + zone.structureTier());
                            return zone.tier();
                        })))
                .then(Commands.literal("dev")
                        .then(Commands.literal("visual_clear").executes(context -> discardVisual(context.getSource(), false)))
                        .then(Commands.literal("visual_busy_clear").executes(context -> discardVisual(context.getSource(), true)))
                        .then(Commands.literal("visuals")
                                .then(Commands.literal("begin").executes(context -> VisualScenes.begin(context.getSource())))
                                .then(Commands.literal("end").executes(context -> VisualScenes.end(context.getSource()))))
                        .then(Commands.literal("verify").executes(context -> verify(context.getSource())))
                        .then(Commands.literal("bard_verify").executes(context -> BardBowChecks.verify(context.getSource())))
                        .then(Commands.literal("combat_verify").executes(context -> CombatChecks.verify(context.getSource())))
                        .then(Commands.literal("attributes_verify").executes(context -> MobAttributeChecks.verify(context.getSource())))
                        .then(Commands.literal("diving_verify").executes(context -> DivingGearChecks.verify(context.getSource())))
                        .then(Commands.literal("underwater_light_verify").executes(context -> UnderwaterLightChecks.start(context.getSource())))
                        .then(Commands.literal("underwater_ats_verify")
                                .then(Commands.argument("label", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .executes(context -> UnderwaterLightChecks.startAts(context.getSource(),
                                                com.mojang.brigadier.arguments.StringArgumentType.getString(context, "label")))))
                        .then(Commands.literal("realm_verify").executes(context -> RealmGenerationChecks.verify(context.getSource())))
                        .then(Commands.literal("diving_kit").executes(context -> DivingGearChecks.kit(context.getSource(), false)))
                        .then(Commands.literal("diving_clean").executes(context -> DivingGearChecks.kit(context.getSource(), true)))
                        .then(Commands.literal("combat_watch").executes(context -> CombatAudit.watch(context.getSource(), true)))
                        .then(Commands.literal("combat_watch_off").executes(context -> CombatAudit.watch(context.getSource(), false)))
                        .then(Commands.literal("fixture_verify").executes(context -> fixtureVerify(context.getSource())))
                        .then(Commands.literal("enderman_verify").executes(context -> endermanVerify(context.getSource())))
                        .then(Commands.literal("terrain").executes(context -> {
                            if (!requireDev(context.getSource())) return 0;
                            if (terrainSource != null) {
                                context.getSource().sendFailure(Component.literal("Замер рельефа уже идёт."));
                                return 0;
                            }
                            terrainSource = context.getSource();
                            HEIGHTS.clear();
                            report(terrainSource, "TERRAIN START seed=" + terrainSource.getLevel().getSeed()
                                    + " samples=1024 grid=256; замер без размещения блоков");
                            return 1;
                        }))));
    }

    private static void report(CommandSourceStack source, String message) {
        if (source.isSilent()) Dev.log(source.getServer(), "[TLDB CHECK] {}", message);
        source.sendSuccess(() -> Component.literal("[TLDB CHECK] " + message), false);
    }

    private static int discardVisual(CommandSourceStack source, boolean busyOnly) {
        if (!requireDev(source)) return 0;
        String tag = busyOnly ? "tk.visual_busy" : "tk.visual";
        var targets = new ArrayList<net.minecraft.world.entity.Entity>();
        for (var entity : source.getServer().overworld().getAllEntities()) {
            if (entity.getTags().contains(tag)) targets.add(entity);
        }
        targets.forEach(net.minecraft.world.entity.Entity::discard);
        return targets.size();
    }

    private static boolean requireDev(CommandSourceStack source) {
        if (Dev.on(source.getServer())) return true;
        source.sendFailure(Component.literal("Для тестов включи датапак tldb_testkit."));
        return false;
    }

    private static void check(CommandSourceStack source, boolean condition, String name) {
        if (!condition) {
            com.mojang.logging.LogUtils.getLogger().error("[TLDB CHECK] FAIL {}", name);
            source.sendFailure(Component.literal("[TLDB CHECK] FAIL " + name));
            throw new IllegalStateException("TLDB CHECK FAIL " + name);
        }
        report(source, "PASS " + name);
    }

    public static int verify(CommandSourceStack source) {
        if (!requireDev(source)) return 0;
        check(source, MountainDepth.tier(100, 0, false, 0) == 0, "surface");
        check(source, MountainDepth.tier(-40, 0, false, 0) == 1, "depth boundary -40");
        check(source, MountainDepth.tier(-41, 0, false, 0) == 2, "deep boundary -41");
        check(source, MountainDepth.tier(100, 31, true, 0) == 0, "mountain shallow");
        check(source, MountainDepth.tier(100, 32, true, 0) == 1, "mountain 32");
        check(source, MountainDepth.tier(100, 80, true, 0) == 2, "mountain 80");
        check(source, MountainDepth.tier(100, 80, false, 0) == 0, "roof without mountain");
        check(source, MountainDepth.tier(100, 0, false, 2) == 2, "structure above zero");
        check(source, MountainDepth.tier(-41, 80, true, 2) == 2, "strongest tier once");

        ServerLevel level = source.getServer().overworld();
        var zombie = EntityType.ZOMBIE.create(level);
        zombie.setPos(0.5, -50, 0.5);
        var health = zombie.getAttribute(Attributes.MAX_HEALTH);
        var sentinel = ResourceLocation.fromNamespaceAndPath("tldb", "test_other_mod");
        health.addPermanentModifier(new AttributeModifier(sentinel, 12, AttributeModifier.Operation.ADD_VALUE));
        double before = zombie.getMaxHealth();
        MountainDepth.initialize(zombie);
        check(source, health.hasModifier(sentinel) && zombie.getMaxHealth() > before, "preserve other modifiers");
        check(source, Math.abs(zombie.getMaxHealth() - before * 1.8) < 0.001,
                "actual depth attribute amount");
        zombie.setHealth(7);
        double maximum = zombie.getMaxHealth();
        MountainDepth.initialize(zombie);
        check(source, zombie.getHealth() == 7 && zombie.getMaxHealth() == maximum, "retry no heal or stack");
        var saved = new net.minecraft.nbt.CompoundTag();
        zombie.saveWithoutId(saved);
        var restored = EntityType.ZOMBIE.create(level);
        restored.load(saved);
        MountainDepth.initialize(restored);
        check(source, restored.getHealth() == 7 && restored.getMaxHealth() == maximum, "save reload idempotent");
        restored.removeTag("tldb.init_d");
        MountainDepth.initialize(restored);
        check(source, restored.getHealth() == 7 && restored.getMaxHealth() == maximum, "legacy modifier without tag");

        verifyEfficiency(source, level, true);
        verifyEfficiency(source, source.getServer().getLevel(Level.NETHER), false);
        report(source, "VERIFY COMPLETE");
        return 1;
    }

    private static void verifyEfficiency(CommandSourceStack source, ServerLevel level, boolean overworld) {
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "TLDBCheck"));
        player.setPos(0.5, 100, 0.5);
        player.setOnGround(true);
        var efficiency = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY);
        var state = Blocks.STONE.defaultBlockState();
        var pos = player.blockPosition();
        for (var item : List.of(Items.NETHERITE_PICKAXE, Items.DIAMOND_PICKAXE, Items.GOLDEN_PICKAXE)) {
            ItemStack tool = new ItemStack(item);
            tool.enchant(efficiency, 5);
            player.setItemSlot(EquipmentSlot.MAINHAND, tool);
            var attribute = player.getAttribute(Attributes.MINING_EFFICIENCY);
            attribute.setBaseValue(0);
            float base = player.getDigSpeed(state, pos);
            attribute.setBaseValue(26);
            float enchanted = player.getDigSpeed(state, pos);
            boolean reduced = overworld ? item == Items.NETHERITE_PICKAXE : item == Items.DIAMOND_PICKAXE;
            double expected = (reduced ? 26 / TldbSettings.efficiencyDivisor() : 26) * WorldTier.digFactor(player, state);
            check(source, Math.abs(enchanted - base - expected) < 0.01,
                    "dig entry point " + level.dimension().location() + " " + item + " bonus=" + (enchanted - base));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, 1));
            check(source, Math.abs(player.getDigSpeed(state, pos) - enchanted * 1.4) < 0.01, "haste after efficiency " + item);
            player.removeAllEffects();
        }
    }

    private static int fixtureVerify(CommandSourceStack source) {
        if (!requireDev(source)) return 0;
        ServerLevel level = source.getServer().overworld();
        for (int[] sample : new int[][] {{202, 2}, {270, 1}, {307, 0}}) {
            BlockPos pos = new BlockPos(1360, sample[0], 1200);
            check(source, level.hasChunkAt(pos.offset(-8, 0, -8)) && level.hasChunkAt(pos.offset(8, 0, 8)), "fixture loaded");
            var zone = MountainDepth.zone(level, pos);
            check(source, zone.tier() == sample[1], "actual mountain zone y=" + sample[0] + " " + zone);
            var mob = EntityType.ZOMBIE.create(level);
            mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), net.minecraft.world.entity.MobSpawnType.COMMAND, null);
            mob.setNoAi(true);
            mob.setPersistenceRequired();
            mob.addTag("tk.mountain");
            level.addFreshEntity(mob);
            double before = mob.getMaxHealth();
            MountainDepth.initialize(mob);
            var modifier = mob.getAttribute(Attributes.MAX_HEALTH)
                    .getModifier(ResourceLocation.fromNamespaceAndPath("tldb", "depth_hp"));
            check(source, sample[1] == 0 ? modifier == null : modifier != null && Math.abs(modifier.amount() - sample[1] * 0.4) < 0.001,
                    "spawned mob depth modifier y=" + sample[0] + " maxHP=" + mob.getMaxHealth() + " before=" + before);
            mob.discard();
        }
        check(source, MountainDepth.zone(level, new BlockPos(1360, 314, 1200)).tier() == 0, "thin stone roof");
        report(source, "FIXTURE COMPLETE");
        return 1;
    }

    private static int endermanVerify(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!requireDev(source)) return 0;
        var player = source.getPlayerOrException();
        if (VisualScenes.begin(source) == 0) return 0;
        boolean wasWatching = player.getTags().contains("tldb.ender_watch");
        player.addTag("tldb.ender_watch");
        var level = player.server.overworld();
        var enderman = EntityType.ENDERMAN.create(level);
        boolean awaitingReturn = false;
        try {
            // The existing test range supplies a loaded, walkable floor. The mob cannot attack during this check.
            player.teleportTo(level, 1220.5, 237, 1210.5, 0, 0);
            enderman.moveTo(1228.5, 237, 1210.5, 0, 0);
            enderman.setNoAi(true);
            enderman.addTag("tk.ender");
            level.addFreshEntity(enderman);
            enderman.setTarget(player);
            var goal = new insane96mcp.enhancedai.module.mobs.teleportanticheese.TeleportAntiCheeseGoal(enderman);
            goal.canUse(); // Populates the goal's target. This test exercises its actual teleport operation.
            var before = player.position();
            goal.start();
            // Acknowledge the diagnostic move before normal movement packets resume.
            player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
            check(source, before.distanceToSqr(player.position()) > 1, "Enhanced AI enderman moved actual player");
            report(source, "ENDERMAN COMPLETE from=" + before + " to=" + player.position());
            player.sendSystemMessage(Component.literal("[Тест эндермена] Перенос на "
                    + Math.round(before.distanceTo(player.position())) + " блоков выполнен. Возвращение через 5 секунд."));
            endermanReturn = player.getUUID();
            endermanServer = player.server;
            endermanReturnAt = player.server.getTickCount() + 100;
            awaitingReturn = true;
            return 1;
        } finally {
            enderman.discard();
            if (!wasWatching) player.removeTag("tldb.ender_watch");
            if (!awaitingReturn) VisualScenes.end(source);
        }
    }

    @SubscribeEvent
    public static void terrainTick(ServerTickEvent.Post event) {
        if (endermanReturn != null && endermanServer == event.getServer()
                && event.getServer().getTickCount() >= endermanReturnAt) {
            var player = event.getServer().getPlayerList().getPlayer(endermanReturn);
            endermanReturn = null;
            endermanServer = null;
            if (player != null) {
                try { VisualScenes.end(player.createCommandSourceStack()); }
                catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
                    com.mojang.logging.LogUtils.getLogger().error("[TLDB CHECK] enderman restore failed", exception);
                }
            }
        }
        if (terrainSource == null) return;
        if (terrainSource.getServer() != event.getServer() || !Dev.on(event.getServer())) {
            terrainSource = null;
            HEIGHTS.clear();
            return;
        }
        ServerLevel level = terrainSource.getLevel();
        var generator = level.getChunkSource().getGenerator();
        for (int count = 0; count < 4 && HEIGHTS.size() < 1024; count++) {
            int index = HEIGHTS.size();
            int x = (index % 32 - 16) * 256;
            int z = (index / 32 - 16) * 256;
            HEIGHTS.add(generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG,
                    level, level.getChunkSource().randomState()));
        }
        if (HEIGHTS.size() != 1024) return;
        Collections.sort(HEIGHTS);
        long mountains = HEIGHTS.stream().filter(y -> y >= 160).count();
        long capped = HEIGHTS.stream().filter(y -> y >= level.getMaxBuildHeight() - 4).count();
        report(terrainSource, "TERRAIN COMPLETE seed=" + level.getSeed() + " min=" + HEIGHTS.getFirst()
                + " p50=" + HEIGHTS.get(512) + " p90=" + HEIGHTS.get(921) + " max=" + HEIGHTS.getLast()
                + " mountain_samples=" + mountains + " near_ceiling=" + capped);
        terrainSource = null;
        HEIGHTS.clear();
    }
}
