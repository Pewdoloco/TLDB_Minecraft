package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;

/** One depth assignment per mob, using the existing TLDB modifier IDs. */
public final class MountainDepth {
    private static final TagKey<Biome> MOUNTAINS = TagKey.create(Registries.BIOME, id("mountains"));
    private static final TagKey<Structure> STRUCTURES = TagKey.create(Registries.STRUCTURE, id("mountain_depth"));
    private static final TagKey<Structure> DEEP_STRUCTURES = TagKey.create(Registries.STRUCTURE, id("mountain_depth_deep"));
    private static final ResourceLocation HEALTH = id("depth_hp");
    private static final ResourceLocation DAMAGE = id("depth_dmg");
    private static final String INITIALIZED = "tldb.init_d";
    private static final int[][] COLUMNS = {{0, 0}, {8, 0}, {-8, 0}, {0, 8}, {0, -8}};

    private MountainDepth() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("tldb", path);
    }

    public record Zone(int tier, int cover, boolean mountain, int structureTier) {}

    public static int tier(int y, int cover, boolean mountain, int structureTier) {
        int absolute = y < -40 ? 2 : y <= 0 ? 1 : 0;
        int relative = mountain && cover >= 80 ? 2 : mountain && cover >= 32 ? 1 : 0;
        return Math.max(absolute, Math.max(relative, structureTier));
    }

    public static Zone zone(ServerLevel level, BlockPos pos) {
        int absolute = tier(pos.getY(), 0, false, 0);
        if (level.dimension() != Level.OVERWORLD || !GameplayModules.enabled(level, "#mountain_depth")) {
            return new Zone(absolute, 0, false, 0);
        }
        // Broad natural stone cover distinguishes a massif from leaves or a building roof.
        int cover = Integer.MAX_VALUE;
        int mountainColumns = 0;
        int rockColumns = 0;
        for (int[] offset : COLUMNS) {
            BlockPos column = pos.offset(offset[0], 0, offset[1]);
            if (!level.hasChunkAt(column)) return new Zone(absolute, 0, false, 0);
            int surface = level.getHeight(Heightmap.Types.OCEAN_FLOOR, column.getX(), column.getZ());
            cover = Math.min(cover, surface - pos.getY());
            if (surface >= 128 && level.getBiome(new BlockPos(column.getX(), surface - 1, column.getZ())).is(MOUNTAINS)) {
                mountainColumns++;
            }
            int rock = 0;
            int top = surface - 1;
            int bottom = Math.max(pos.getY() + 3, surface - 48);
            for (int y = bottom; y <= top; ++y) {
                if (level.getBlockState(new BlockPos(column.getX(), y, column.getZ())).is(BlockTags.BASE_STONE_OVERWORLD)) rock++;
            }
            if (rock >= 16) rockColumns++;
        }
        boolean mountain = mountainColumns >= 3 && rockColumns >= 4 && !level.canSeeSky(pos);
        int structure = 0;
        // Piece bounds, rather than an entire complex bounding box, protect adjacent open areas.
        if (cover >= 12 && rockColumns >= 3 && !level.canSeeSky(pos)) {
            if (level.structureManager().getStructureWithPieceAt(pos, DEEP_STRUCTURES).isValid()) structure = 2;
            else if (level.structureManager().getStructureWithPieceAt(pos, STRUCTURES).isValid()) structure = 1;
        }
        return new Zone(tier(pos.getY(), cover, mountain, structure), cover, mountain, structure);
    }

    public static int initialize(LivingEntity mob) {
        if (!(mob.level() instanceof ServerLevel level) || mob.getTags().contains(INITIALIZED)) return 0;
        int tier = zone(level, mob.blockPosition()).tier();
        mob.addTag(INITIALIZED);
        if (tier == 0) return 0;
        var health = mob.getAttribute(Attributes.MAX_HEALTH);
        var damage = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        // Saved mobs may already contain a TLDB modifier but lack the legacy initialization tag.
        boolean alreadyBuffed = health != null && health.hasModifier(HEALTH);
        if (health != null && !alreadyBuffed) {
            health.addPermanentModifier(new AttributeModifier(HEALTH, tier * 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        if (damage != null && !damage.hasModifier(DAMAGE)) {
            damage.addPermanentModifier(new AttributeModifier(DAMAGE, tier * 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        if (!alreadyBuffed) mob.setHealth(mob.getMaxHealth());
        return tier;
    }
}
