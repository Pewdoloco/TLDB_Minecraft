package pewdoloco.tldb;

import com.mojang.authlib.GameProfile;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.UUID;

/** Runs native datapack commands outside the calling command context; no real player edits. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class UnderwaterLightChecks {
    private static CommandSourceStack pending;
    private static CommandSourceStack atsPending;
    private static String atsLabel;
    private record Sample(String main, String off, int dry, int wet) {}
    private static final Sample[] SAMPLES = {
        new Sample("minecraft:torch", "minecraft:air", 14, 0),
        new Sample("minecraft:soul_torch", "minecraft:air", 10, 0),
        new Sample("minecraft:redstone_torch", "minecraft:air", 7, 0),
        new Sample("hardcore_torches:lit_torch", "minecraft:air", 14, 0),
        new Sample("hardcore_torches:lit_soul_torch", "minecraft:air", 10, 0),
        new Sample("hardcore_torches:smoldering_torch", "minecraft:air", 8, 0),
        new Sample("minecraft:glowstone", "minecraft:air", 15, 0),
        new Sample("minecraft:lantern", "minecraft:air", 15, 15),
        new Sample("minecraft:air", "minecraft:soul_lantern", 10, 10),
        new Sample("hardcore_torches:lit_lantern", "minecraft:air", 15, 15),
        new Sample("minecraft:air", "hardcore_torches:lit_soul_lantern", 10, 10),
        new Sample("minecraft:torch", "minecraft:soul_lantern", 14, 10),
        new Sample("minecraft:soul_lantern", "minecraft:torch", 14, 10),
        new Sample("minecraft:lantern", "minecraft:soul_lantern", 15, 15),
        new Sample("minecraft:air", "minecraft:air", 0, 0)
    };
    private UnderwaterLightChecks() {}

    public static int start(CommandSourceStack source) {
        if (!Dev.on(source.getServer()) || pending != null || atsPending != null) return 0;
        pending = source;
        return 1;
    }

    /** TEST-0036: controlled native fixture, never changes real players or registered mobs. */
    public static int startAts(CommandSourceStack source, String label) {
        if (!Dev.on(source.getServer()) || pending != null || atsPending != null) return 0;
        if (!label.matches("[A-Za-z0-9_-]{1,48}")) {
            source.sendFailure(Component.literal("ATS UNDERWATER REFUSED invalid label")); return 0;
        }
        atsPending = source; atsLabel = label;
        return 1;
    }

    private record AtsHands(String id, String main, String off) {}

    private static java.util.List<AtsHands> atsHands() {
        var result = new java.util.ArrayList<AtsHands>();
        result.add(new AtsHands("empty", "minecraft:air", "minecraft:air"));
        String[] names = {"stone", "torch", "glowstone", "phial", "lantern", "soul_lantern",
                "hardcore_torches:lit_lantern", "hardcore_torches:lit_soul_lantern"};
        for (String name : names) {
            String item = name.equals("phial") || name.contains(":") ? name : "minecraft:" + name;
            result.add(new AtsHands(name.replace(':', '_') + "_main", item, "minecraft:air"));
            result.add(new AtsHands(name.replace(':', '_') + "_off", "minecraft:air", item));
        }
        String[][] mixed = {{"torch","soul_lantern"},{"soul_lantern","torch"},
                {"torch","lantern"},{"lantern","torch"},{"stone","soul_lantern"},
                {"soul_lantern","stone"},{"stone","lantern"},{"lantern","stone"},
                {"lantern","soul_lantern"},{"soul_lantern","lantern"},
                {"torch","glowstone"},{"stone","stone"}};
        for (String[] pair : mixed) result.add(new AtsHands(pair[0] + "_" + pair[1],
                "minecraft:" + pair[0], "minecraft:" + pair[1]));
        if (result.size() != 29) throw new IllegalStateException("H configuration count");
        return result;
    }

    private static ItemStack atsItem(String name) {
        if (!name.equals("phial")) return item(name);
        var stack = new ItemStack(Items.GLASS_BOTTLE);
        var data = new CompoundTag(); data.putString("tldb_unique", "phial");
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        return stack;
    }

    private static ItemStack atsSilver(net.minecraft.world.item.Item item, String id) {
        var stack = new ItemStack(item); var data = new CompoundTag(); data.putString("tldb_unique", id);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data)); return stack;
    }

    private static com.google.gson.JsonObject atsMeasure(net.minecraft.server.level.ServerLevel level,
            BlockPos center, String id, AtsHands hands, boolean wet, String factor) {
        var profile = new GameProfile(UUID.nameUUIDFromBytes(("TEST0036:" + id).getBytes(java.nio.charset.StandardCharsets.UTF_8)), "TLDBAtsProbe");
        var player = new FakePlayer(level, profile);
        var mob = new net.minecraft.world.entity.monster.Zombie(level);
        mob.setUUID(UUID.nameUUIDFromBytes(("TEST0036:mob:" + id).getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        mob.setNoAi(true); mob.setPos(center.getX() + 1.5, center.getY() - 1, center.getZ() + 0.5);
        try {
            for (var pos : BlockPos.betweenClosed(center.offset(-1,-1,-1),center.offset(1,1,1)))
                level.setBlock(pos, (wet ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 3);
            player.setPos(center.getX() + 0.5, center.getY() - 1, center.getZ() + 0.5);
            player.setOnGround(true);
            player.setItemSlot(EquipmentSlot.MAINHAND, atsItem(hands.main));
            player.setItemSlot(EquipmentSlot.OFFHAND, atsItem(hands.off));
            if (factor.equals("sneak")) {
                player.setShiftKeyDown(true); player.setPose(net.minecraft.world.entity.Pose.CROUCHING);
            }
            if (factor.equals("crawl")) {
                player.setSwimming(true); player.setPose(net.minecraft.world.entity.Pose.SWIMMING);
            }
            if (factor.equals("invisibility")) player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.INVISIBILITY, 1200, 0, false, false));
            if (factor.equals("silver1") || factor.equals("silver2"))
                player.setItemSlot(EquipmentSlot.CHEST, atsSilver(Items.CHAINMAIL_CHESTPLATE, "mithril_chest"));
            if (factor.equals("silver2"))
                player.setItemSlot(EquipmentSlot.LEGS, atsSilver(Items.CHAINMAIL_LEGGINGS, "ithil_legs"));
            if (factor.equals("enchanted_armor") || factor.equals("enchanted_hand")) {
                var registry = player.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
                if (factor.equals("enchanted_armor")) {
                    var stack = new ItemStack(Items.IRON_CHESTPLATE);
                    stack.enchant(registry.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROTECTION), 1);
                    player.setItemSlot(EquipmentSlot.CHEST, stack);
                } else player.getMainHandItem().enchant(registry.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING), 1);
            }
            // Refresh actual native fluid flags before measuring; no invented submerged subclass.
            for (int i=0;i<4;i++) player.baseTick();
            if (UnderwaterHandLight.submerged(player) != wet) throw new IllegalStateException("ATS fixture eye fluid mismatch: " + id);
            if (factor.equals("crawl")) { player.setSwimming(true); player.setPose(net.minecraft.world.entity.Pose.SWIMMING); }
            if (factor.equals("sneak")) { player.setShiftKeyDown(true); player.setPose(net.minecraft.world.entity.Pose.CROUCHING); }
            // Every row has its own deterministic UUID; warmup order is identical in B0 and C.
            for (int i=0;i<4;i++) {
                if (factor.equals("moving")) player.setPos(player.getX()+0.01,player.getY(),player.getZ());
                com.example.soundattract.event.StealthDetectionEvents.getRealisticStealthDetectionRange(player,mob,level);
            }
            var report = new com.google.gson.JsonObject();
            report.addProperty("id",id); report.addProperty("factor",factor); report.addProperty("wet",wet);
            var values = new com.google.gson.JsonArray();
            for (int i=0;i<3;i++) {
                if (factor.equals("moving")) player.setPos(player.getX()+0.01,player.getY(),player.getZ());
                double value = com.example.soundattract.event.StealthDetectionEvents.getRealisticStealthDetectionRange(player,mob,level);
                if (!Double.isFinite(value)) throw new IllegalStateException("Nonfinite ATS result " + id);
                var sample = new com.google.gson.JsonObject(); sample.addProperty("value",value);
                sample.addProperty("hex",Double.toHexString(value));
                sample.addProperty("bits",Long.toUnsignedString(Double.doubleToRawLongBits(value),16)); values.add(sample);
            }
            report.add("samples",values);
            var input = new com.google.gson.JsonObject();
            input.addProperty("playerUUID",player.getUUID().toString()); input.addProperty("mobUUID",mob.getUUID().toString());
            input.addProperty("pose",player.getPose().toString()); input.addProperty("crouching",player.isCrouching());
            input.addProperty("visuallyCrawling",player.isVisuallyCrawling());
            input.addProperty("nativeInWater",player.isInWater()); input.addProperty("nativeUnderWater",player.isUnderWater());
            input.addProperty("eyeWater",UnderwaterHandLight.submerged(player));
            input.addProperty("mainAllowed",UnderwaterHandLight.allowed(player.getMainHandItem()));
            input.addProperty("offAllowed",UnderwaterHandLight.allowed(player.getOffhandItem()));
            input.addProperty("main",player.getMainHandItem().toString()); input.addProperty("off",player.getOffhandItem().toString());
            input.addProperty("mainComponents",player.getMainHandItem().getComponents().toString());
            input.addProperty("offComponents",player.getOffhandItem().getComponents().toString());
            input.addProperty("x",player.getX()); input.addProperty("y",player.getY()); input.addProperty("z",player.getZ());
            input.addProperty("eyeY",player.getEyeY()); input.addProperty("silverPieces",MithrilSet.worn(player));
            input.addProperty("invisible",player.isInvisible()); input.addProperty("health",player.getHealth());
            input.addProperty("mobNoAI",mob.isNoAi()); input.addProperty("mobHealth",mob.getHealth());
            input.addProperty("blockFeet",level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,player.blockPosition()));
            input.addProperty("blockAbove",level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,player.blockPosition().above()));
            input.addProperty("skyFeet",level.getBrightness(net.minecraft.world.level.LightLayer.SKY,player.blockPosition()));
            input.addProperty("canSeeSky",level.canSeeSky(player.blockPosition()));
            input.addProperty("dayTime",level.getDayTime()%24000); input.addProperty("raining",level.isRaining());
            input.addProperty("thundering",level.isThundering()); input.addProperty("dimension",level.dimension().location().toString());
            input.addProperty("biome",level.getBiome(player.blockPosition()).unwrapKey().map(k->k.location().toString()).orElse("unknown"));
            input.addProperty("perfTier",com.example.soundattract.event.StealthDetectionEvents.getPerfTier(level).toString());
            var playerNbt=new CompoundTag(); player.saveWithoutId(playerNbt); input.addProperty("playerNBT",playerNbt.toString());
            var mobNbt=new CompoundTag(); mob.saveWithoutId(mobNbt); input.addProperty("mobNBT",mobNbt.toString());
            report.add("input",input); report.addProperty("warmupCalls",4);
            report.addProperty("status","measured-native-controlled");
            return report;
        } finally { player.getInventory().clearContent(); player.discard(); mob.discard(); }
    }

    @SubscribeEvent
    public static void atsTick(ServerTickEvent.Post event) {
        if (atsPending == null || atsPending.getServer() != event.getServer()) return;
        var source=atsPending; String label=atsLabel; atsPending=null; atsLabel=null;
        if (!Dev.on(event.getServer())) { source.sendFailure(Component.literal("ATS UNDERWATER REFUSED Dev disabled")); return; }
        var level=event.getServer().overworld(); var center=new BlockPos(1296,level.getMaxBuildHeight()-9,1264);
        var cells=BlockPos.betweenClosedStream(center.offset(-2,-2,-2),center.offset(2,2,2)).map(BlockPos::immutable).toList();
        if (cells.stream().anyMatch(pos->!level.getBlockState(pos).isAir())) {
            source.sendFailure(Component.literal("ATS UNDERWATER REFUSED occupied fixture; no blocks changed")); return;
        }
        var saved=cells.stream().map(level::getBlockState).toList();
        var data=(net.minecraft.world.level.storage.ServerLevelData)level.getLevelData();
        long time=level.getDayTime(); boolean rain=data.isRaining(),thunder=data.isThundering();
        int clearTime=data.getClearWeatherTime(),rainTime=data.getRainTime(),thunderTime=data.getThunderTime();
        try {
            var dir=event.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("data/tldb_ats_checks");
            java.nio.file.Files.createDirectories(dir); var output=dir.resolve(label+".json");
            if (java.nio.file.Files.exists(output)) throw new IllegalStateException("Refuse overwritten ATS label " + label);
            for (var pos:cells) level.setBlock(pos,Blocks.BARRIER.defaultBlockState(),3);
            level.setDayTime(18000); level.setWeatherParameters(6000,6000,false,false);
            var report=new com.google.gson.JsonObject(); report.addProperty("task","TASK-0029");
            report.addProperty("test","TEST-0036"); report.addProperty("label",label);
            report.addProperty("world",event.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toString());
            report.addProperty("gameTime",level.getGameTime()); report.addProperty("nativeApi","StealthDetectionEvents.getRealisticStealthDetectionRange(Player,Mob,Level)D");
            report.addProperty("fixture","unspawned deterministic FakePlayer/Zombie; actual fluid flags via baseTick; no real actors changed");
            var rows=new com.google.gson.JsonArray();
            for (boolean wet:new boolean[]{false,true}) for (var hands:atsHands())
                rows.add(atsMeasure(level,center,"H_"+(wet?"wet_":"dry_")+hands.id,hands,wet,"standing"));
            report.addProperty("H",rows.size());
            String[] factors={"moving","sneak","crawl","invisibility","enchanted_armor","enchanted_hand","silver1","silver2","day","night","rain","thunder"};
            for (String factor:factors) for(boolean wet:new boolean[]{false,true}) for(String control:new String[]{"stone","lantern"}) {
                level.setDayTime(factor.equals("day")?6000:18000);
                level.setWeatherParameters(6000,6000,factor.equals("rain")||factor.equals("thunder"),factor.equals("thunder"));
                rows.add(atsMeasure(level,center,"P_"+factor+"_"+(wet?"wet_":"dry_")+control,
                        new AtsHands(control,"minecraft:"+control,"minecraft:air"),wet,factor));
            }
            report.add("rows",rows);
            var limits=new com.google.gson.JsonArray();
            for(String limit:new String[]{"P stationary covered by H; other P cases are controlled native inputs, not natural AI",
                    "Environmental camouflage follows current biome/context; a changed camo branch is not independently forced",
                    "Item camouflage/profile overrides/stealth-disabled/performance fallback: static/current-config only, not forced",
                    "Artificial block-light/sky propagation not tested synchronously; normal source world light input recorded",
                    "FakePlayer native fluid flags and pose recorded; no claim of real client stance/movement",
                    "No direct control of ATS private caches; deterministic unique UUID plus four warmup calls, exact samples allow stability checks"}) limits.add(limit);
            report.add("limits",limits); report.addProperty("P",rows.size()-58);
            java.nio.file.Files.writeString(output,new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(report),
                    java.nio.charset.StandardCharsets.UTF_8,java.nio.file.StandardOpenOption.CREATE_NEW);
            source.sendSuccess(()->Component.literal("ATS UNDERWATER COMPLETE label="+label+" H=58 P=48 rows=106 output="+output),false);
        } catch(Exception ex) { source.sendFailure(Component.literal("ATS UNDERWATER FAIL label="+label+": "+ex)); }
        finally {
            for(int i=0;i<cells.size();i++)level.setBlock(cells.get(i),saved.get(i),3);
            level.setDayTime(time);data.setRaining(rain);data.setThundering(thunder);
            data.setClearWeatherTime(clearTime);data.setRainTime(rainTime);data.setThunderTime(thunderTime);
        }
    }

    private static ItemStack item(String name) {
        var id = ResourceLocation.parse(name);
        if (!BuiltInRegistries.ITEM.containsKey(id)) throw new IllegalStateException("missing " + name);
        return new ItemStack(BuiltInRegistries.ITEM.get(id));
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (pending == null || pending.getServer() != event.getServer()) return;
        var source = pending; pending = null;
        var level = source.getServer().overworld();
        var center = new BlockPos(1232, level.getMaxBuildHeight() - 9, 1216);
        var cells = BlockPos.betweenClosedStream(center.offset(-1, -1, -1), center.offset(1, 1, 1))
                .map(BlockPos::immutable).toList();
        // Refuse an occupied fixture area instead of replacing a player's blocks.
        if (cells.stream().anyMatch(pos -> !level.getBlockState(pos).isAir())) {
            source.sendFailure(Component.literal("UNDERWATER LIGHT FAIL: fixture area occupied; no blocks changed")); return;
        }
        var saved = cells.stream().map(level::getBlockState).toList();
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "TLDBLightProbe"));
        var objective = level.getScoreboard().getObjective("tldb.light");
        int passed = 0;
        try {
            if (objective == null) throw new IllegalStateException("tldb.light objective missing");
            // Check every native hanging/waterlogged state, not just the datapack's hand score.
            for (String name : new String[] {"minecraft:lantern", "minecraft:soul_lantern",
                    "hardcore_torches:lit_lantern", "hardcore_torches:lit_soul_lantern",
                    "hardcore_torches:unlit_lantern", "hardcore_torches:unlit_soul_lantern"}) {
                var id = ResourceLocation.parse(name);
                if (!BuiltInRegistries.BLOCK.containsKey(id)) throw new IllegalStateException("missing block " + name);
                int expected = name.contains("unlit_") ? 0 : name.contains("soul_") ? 10 : 15;
                for (var state : BuiltInRegistries.BLOCK.get(id).getStateDefinition().getPossibleStates()) {
                    if (state.getLightEmission() != expected || state.getLightEmission(level, center) != expected)
                        throw new IllegalStateException("native light " + state + " expected=" + expected
                                + " actual=" + state.getLightEmission());
                    passed++;
                }
            }
            for (var pos : cells) level.setBlock(pos, Blocks.BARRIER.defaultBlockState(), 2);
            player.setPos(center.getX() + 0.5, center.getY() + 0.5 - player.getEyeHeight(), center.getZ() + 0.5);
            for (boolean wet : new boolean[] {false, true}) {
                level.setBlock(center, (wet ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 2);
                if (UnderwaterHandLight.submerged(player) != wet) throw new IllegalStateException("head fluid mismatch");
                for (var sample : SAMPLES) {
                    player.setItemSlot(EquipmentSlot.MAINHAND, item(sample.main));
                    player.setItemSlot(EquipmentSlot.OFFHAND, item(sample.off));
                    int expected = wet ? sample.wet : sample.dry;
                    source.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack()
                            .withPermission(4).withSuppressedOutput(), "function tldb:dynlight/level");
                    int actual = level.getScoreboard().getOrCreatePlayerScore(player, objective).get();
                    if (actual != expected) throw new IllegalStateException(sample + " wet=" + wet + " actual=" + actual);
                    passed++;
                }
                var phial = new ItemStack(Items.GLASS_BOTTLE); var data = new CompoundTag();
                data.putString("tldb_unique", "phial"); phial.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
                player.setItemSlot(EquipmentSlot.MAINHAND, phial); player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                source.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack()
                        .withPermission(4).withSuppressedOutput(), "function tldb:dynlight/level");
                if (level.getScoreboard().getOrCreatePlayerScore(player, objective).get() != (wet ? 0 : 14))
                    throw new IllegalStateException("phial exception bypassed underwater filter");
                passed++;
            }
            // Waterlogged light blocks must still count as water, avoiding on/off flicker.
            level.setBlock(center, Blocks.LIGHT.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LightBlock.WATERLOGGED, true), 2);
            player.setItemSlot(EquipmentSlot.MAINHAND, item("minecraft:torch"));
            source.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack()
                    .withPermission(4).withSuppressedOutput(), "function tldb:dynlight/level");
            if (!UnderwaterHandLight.submerged(player)
                    || level.getScoreboard().getOrCreatePlayerScore(player, objective).get() != 0)
                throw new IllegalStateException("waterlogged light flicker");
            passed++;
            int count = passed;
            source.sendSuccess(() -> Component.literal("UNDERWATER LIGHT COMPLETE cases=" + count + " failures=0"), false);
        } catch (Exception ex) {
            source.sendFailure(Component.literal("UNDERWATER LIGHT FAIL after=" + passed + ": " + ex));
        } finally {
            for (int i = 0; i < cells.size(); i++) level.setBlock(cells.get(i), saved.get(i), 2);
            if (objective != null) level.getScoreboard().resetSinglePlayerScore(player, objective);
            player.getInventory().clearContent(); player.discard();
        }
    }
}
