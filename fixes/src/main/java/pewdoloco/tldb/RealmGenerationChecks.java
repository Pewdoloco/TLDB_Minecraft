package pewdoloco.tldb;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.ticks.BlackholeTickAccess;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Execute the registered native features and their block filters in an isolated block buffer.
 * No chunks, players, entities, inventories, block entities or scheduled ticks are modified.
 */
public final class RealmGenerationChecks {
    private record Sample(String feature, Block floor, int y, String biome, boolean solid) {}
    private static final Sample[] SAMPLES = {
        new Sample("surface_skeletons", Blocks.GRASS_BLOCK, 72, "plains", false),
        new Sample("cave_skeletons", Blocks.STONE, -8, "plains", false),
        new Sample("deep_cave_skeletons", Blocks.DEEPSLATE, -48, "plains", false),
        new Sample("desert_skeletons", Blocks.SAND, 72, "desert", false),
        new Sample("snow_skeletons", Blocks.SNOW_BLOCK, 72, "snowy_plains", false),
        new Sample("crimson_skeletons", Blocks.CRIMSON_NYLIUM, 72, "crimson_forest", false),
        new Sample("warped_skeletons", Blocks.WARPED_NYLIUM, 72, "warped_forest", false),
        new Sample("dripstone_block_skeletons", Blocks.DRIPSTONE_BLOCK, -8, "dripstone_caves", false),
        new Sample("underground_chambers", Blocks.STONE, 8, "#has_underground_chambers", true),
        new Sample("deep_underground_chambers", Blocks.DEEPSLATE, -48, "#has_deep_underground_chambers", true)
    };
    private RealmGenerationChecks() {}
    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("realmrpg_skeletons", path); }

    private static final class Buffer {
        final ServerLevel level;
        final Sample sample;
        final Block floor;
        final boolean blocked;
        final Holder<Biome> biome;
        final Map<BlockPos, BlockState> blocks = new HashMap<>();
        final WorldGenLevel world;
        Buffer(ServerLevel level, Sample sample, Block floor, boolean blocked, Holder<Biome> biome) {
            this.level = level; this.sample = sample; this.floor = floor; this.blocked = blocked; this.biome = biome;
            world = (WorldGenLevel) Proxy.newProxyInstance(WorldGenLevel.class.getClassLoader(),
                    new Class<?>[] {WorldGenLevel.class}, (proxy, method, args) -> {
                if (args == null) args = new Object[0];
                return switch (method.getName()) {
                    case "getBlockState" -> state((BlockPos) args[0]);
                    case "getFluidState" -> state((BlockPos) args[0]).getFluidState();
                    case "isEmptyBlock" -> state((BlockPos) args[0]).isAir();
                    case "setBlock" -> {
                        var pos = ((BlockPos) args[0]).immutable();
                        if (Math.abs(pos.getX()) > 64 || Math.abs(pos.getZ()) > 64 || Math.abs(pos.getY() - sample.y) > 64)
                            throw new IllegalStateException("feature escaped buffer: " + pos);
                        blocks.put(pos, (BlockState) args[1]); yield true;
                    }
                    case "getBlockEntity" -> null;
                    case "getBiome" -> biome;
                    case "getLevel" -> level; // Native StructureFeature only reads its template manager here.
                    case "getSeed" -> level.getSeed();
                    case "getMinBuildHeight" -> level.getMinBuildHeight();
                    case "getMaxBuildHeight" -> level.getMaxBuildHeight();
                    case "getHeight" -> args.length == 0 ? level.getHeight() : sample.y;
                    case "getBlockTicks", "getFluidTicks" -> BlackholeTickAccess.emptyLevelList();
                    case "getRandom" -> RandomSource.create(41573);
                    case "getLevelData" -> level.getLevelData();
                    case "isClientSide" -> false;
                    case "hasChunk", "hasChunkAt", "ensureCanWrite" -> true;
                    case "blockUpdated", "sendBlockUpdated", "updateNeighborsAt", "setCurrentlyGenerating" -> null;
                    case "toString" -> "TLDBRealmBuffer";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> {
                        if (method.isDefault()) yield InvocationHandler.invokeDefault(proxy, method, args);
                        // No unsafe fallback delegation to ServerLevel or its chunks.
                        throw new UnsupportedOperationException("buffer method: " + method.getName());
                    }
                };
            });
        }
        BlockState state(BlockPos pos) {
            if (sample.solid && blocked) return blocks.getOrDefault(pos, Blocks.GLASS.defaultBlockState());
            return blocks.getOrDefault(pos, (sample.solid || blocked || pos.getY() < sample.y ? floor : Blocks.AIR).defaultBlockState());
        }
    }

    public static int verify(CommandSourceStack source) {
        if (!Dev.on(source.getServer())) return 0;
        var level = source.getServer().overworld();
        int trials = 0;
        try {
            int tags = 0;
            for (var resource : source.getServer().getResourceManager().listResources("tags/block",
                    loc -> loc.getNamespace().equals("realmrpg_skeletons") && loc.getPath().endsWith(".json")).keySet()) {
                String path = resource.getPath().substring("tags/block/".length()).replaceFirst("\\.json$", "");
                var tag = BuiltInRegistries.BLOCK.getTag(TagKey.create(Registries.BLOCK, id(path)));
                require(tag.isPresent() && tag.get().size() > 0, "unloaded/empty block tag " + path); tags++;
            }
            require(tags == 17, "expected 17 restored block tags, got " + tags);
            var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
            for (String extra : new String[] {"aether", "twilight", "undergarden"}) {
                var tag = biomes.getTag(TagKey.create(Registries.BIOME, id("has_extra_" + extra + "_loot")));
                require(tag.isEmpty() || tag.get().size() == 0, "unexpected external loot biome " + extra);
            }
            var configured = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
            var placed = level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
            var generator = level.getChunkSource().getGenerator();
            for (var sample : SAMPLES) {
                Holder<Biome> biome = sample.biome.startsWith("#")
                        ? biomes.getTag(TagKey.create(Registries.BIOME, id(sample.biome.substring(1)))).orElseThrow()
                                .stream().findFirst().orElseThrow()
                        : biomes.getHolderOrThrow(net.minecraft.resources.ResourceKey.create(Registries.BIOME,
                                ResourceLocation.withDefaultNamespace(sample.biome)));
                var feature = configured.get(id(sample.feature));
                var placement = placed.get(id(sample.feature));
                require(feature != null && placement != null, "missing feature " + sample.feature);
                int accepted = 0;
                for (int control = 0; control < 3; control++) {
                    int count = 0;
                    for (int seed = 0; seed < 96; seed++) {
                        var buffer = new Buffer(level, sample, control == 1 ? Blocks.BEDROCK : sample.floor, control == 2, biome);
                        var origin = new BlockPos(0, sample.y, 0); var random = RandomSource.create(seed);
                        var context = new PlacementContext(buffer.world, generator, Optional.of(placement));
                        boolean filters = placement.placement().stream().filter(p -> p instanceof BlockPredicateFilter)
                                .allMatch(p -> p.getPositions(context, random, origin).findAny().isPresent());
                        boolean result = filters && feature.place(buffer.world, generator, random, origin);
                        if (result) { require(!buffer.blocks.isEmpty(), "success without writes " + sample.feature); count++; }
                        trials++;
                    }
                    if (control == 0) { require(count > 0, "no valid placement " + sample.feature); accepted = count; }
                    else require(count == 0, "forbidden " + (control == 1 ? "bedrock" : "obstructed") + " placement " + sample.feature + ": " + count);
                }
                int success = accepted;
                source.sendSuccess(() -> Component.literal("[REALM] " + sample.feature + " valid=" + success
                        + "/96 bedrock=0/96 " + (sample.solid ? "glass" : "obstructed") + "=0/96"), false);
            }
            int count = trials;
            source.sendSuccess(() -> Component.literal("REALM COMPLETE tags=17 trials=" + count + " failures=0 world-writes=0"), false);
            return 1;
        } catch (Throwable ex) {
            source.sendFailure(Component.literal("REALM FAIL trials=" + trials + ": " + ex));
            return 0;
        }
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
