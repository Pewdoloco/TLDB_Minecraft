package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.FossilFeature;
import net.minecraft.world.level.levelgen.feature.FossilFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FossilFeature.class, remap = false)
public abstract class CaveCampFeatureMixin {
    @Unique private static final ResourceLocation TLDB_CAMP = ResourceLocation.fromNamespaceAndPath("tldb", "cave_camp");

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void tldb$placeCaveCamp(FeaturePlaceContext<FossilFeatureConfiguration> context,
                                    CallbackInfoReturnable<Boolean> cir) {
        if (!context.config().fossilStructures.equals(java.util.List.of(TLDB_CAMP))) return;
        WorldGenLevel level = context.level();
        var serverLevel = level.getLevel();
        cir.setReturnValue(false);
        var template = serverLevel.getStructureManager().get(TLDB_CAMP).orElse(null);
        if (template == null) return;

        // A random orientation stays in the same chunk, even when the rotated template has negative offsets.
        var random = context.random();
        var settings = new StructurePlaceSettings().setRotation(Rotation.getRandom(random)).setIgnoreEntities(true);
        BlockPos column = context.origin();
        var footprint = template.getBoundingBox(settings, column);
        int offsetX = column.getX() - footprint.minX();
        int offsetZ = column.getZ() - footprint.minZ();
        int chunkX = column.getX() & ~15;
        int chunkZ = column.getZ() & ~15;
        if (footprint.getXSpan() > 16 || footprint.getZSpan() > 16) return;
        for (int attempt = 0; attempt < 6; ++attempt) {
            if (attempt > 0 || column.getX() + footprint.getXSpan() > chunkX + 16
                    || column.getZ() + footprint.getZSpan() > chunkZ + 16) {
                int y = Math.max(level.getMinBuildHeight() + 2, column.getY() - 9);
                column = new BlockPos(chunkX + random.nextInt(17 - footprint.getXSpan()), y,
                        chunkZ + random.nextInt(17 - footprint.getZSpan()));
            }
            BlockPos corner = tldb$findCaveFloor(level, column, footprint.getXSpan(), footprint.getYSpan(), footprint.getZSpan());
            if (corner != null) {
                BlockPos anchor = corner.offset(offsetX, 0, offsetZ);
                for (int x = 1; x < footprint.getXSpan() - 1; ++x) {
                    for (int z = 1; z < footprint.getZSpan() - 1; ++z) {
                        BlockPos floor = corner.offset(x, -1, z);
                        if (level.getBlockState(floor).isAir()) {
                            level.setBlock(floor, Blocks.COBBLESTONE.defaultBlockState(), 2);
                        }
                    }
                }
                cir.setReturnValue(template.placeInWorld(level, anchor, anchor, settings, random, 2));
                return;
            }
        }
    }

    @Unique
    private static BlockPos tldb$findCaveFloor(WorldGenLevel level, BlockPos column, int width, int height, int length) {
        int top = Math.min(column.getY() + 20, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG,
                column.getX(), column.getZ()) - 8);
        int bottom = Math.max(level.getMinBuildHeight() + 2, column.getY() - 20);
        for (int y = top; y >= bottom; --y) {
            BlockPos corner = new BlockPos(column.getX(), y, column.getZ());
            if (!level.getBlockState(corner).isAir() || level.getBlockState(corner.below()).isAir()) continue;
            if (tldb$fitsCave(level, corner, width, height, length)) return corner;
        }
        return null;
    }

    @Unique
    private static boolean tldb$fitsCave(WorldGenLevel level, BlockPos corner, int width, int height, int length) {
        for (int x = 0; x < width; ++x) {
            for (int z = 0; z < length; ++z) {
                BlockPos floor = corner.offset(x, -1, z);
                if (level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, floor.getX(), floor.getZ()) - floor.getY() < 8) {
                    return false;
                }
                var floorState = level.getBlockState(floor);
                if (!floorState.isFaceSturdy(level, floor, Direction.UP)
                        && (!floorState.isAir() || x == 0 || x == width - 1 || z == 0 || z == length - 1)) return false;
                for (int y = 0; y < height; ++y) {
                    if (!level.getBlockState(corner.offset(x, y, z)).isAir()) return false;
                }
            }
        }
        return true;
    }
}
