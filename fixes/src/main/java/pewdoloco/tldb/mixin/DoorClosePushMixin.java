package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ванильная дыра: кто стоял в проёме, когда дверь закрылась, оказывается внутри створки и может выйти сквозь неё
 * (столкновения не пускают внутрь, но не держат изнутри) — зомби из проёма проходит в дом. При закрытии двери
 * выталкиваем всех живых из створки на ту сторону, где у них центр тела (если там свободно).
 */
@Mixin(value = DoorBlock.class, remap = false)
public abstract class DoorClosePushMixin {
    @Inject(method = "useWithoutItem", at = @At("RETURN"), remap = false)
    private void tldb$afterUse(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        tldb$pushOut(level, pos);
    }

    @Inject(method = "setOpen", at = @At("RETURN"), remap = false)
    private void tldb$afterSetOpen(Entity entity, Level level, BlockState state, BlockPos pos, boolean open, CallbackInfo ci) {
        tldb$pushOut(level, pos);
    }

    @Inject(method = "neighborChanged", at = @At("RETURN"), remap = false)
    private void tldb$afterRedstone(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving, CallbackInfo ci) {
        tldb$pushOut(level, pos);
    }

    @Unique
    private static void tldb$pushOut(Level level, BlockPos pos) {
        if (level.isClientSide) return;
        BlockState s = level.getBlockState(pos);
        if (!(s.getBlock() instanceof DoorBlock) || s.getValue(DoorBlock.OPEN)) return;
        BlockPos lower = s.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        for (BlockPos p : new BlockPos[]{lower, lower.above()}) {
            VoxelShape shape = level.getBlockState(p).getCollisionShape(level, p);
            if (shape.isEmpty()) continue;
            AABB plate = shape.bounds().move(p);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, plate)) tldb$push(level, e, plate);
        }
    }

    @Unique
    private static void tldb$push(Level level, LivingEntity e, AABB plate) {
        AABB box = e.getBoundingBox();
        boolean alongX = plate.getXsize() < plate.getZsize(); // створка тонкая по X или по Z
        double center = alongX ? box.getCenter().x : box.getCenter().z;
        double plateCenter = alongX ? plate.getCenter().x : plate.getCenter().z;
        double half = (alongX ? box.getXsize() : box.getZsize()) / 2 + 0.01;
        double first = center < plateCenter ? (alongX ? plate.minX : plate.minZ) - half : (alongX ? plate.maxX : plate.maxZ) + half;
        double second = center < plateCenter ? (alongX ? plate.maxX : plate.maxZ) + half : (alongX ? plate.minX : plate.minZ) - half;
        for (double c : new double[]{first, second}) {
            Vec3 to = alongX ? new Vec3(c, e.getY(), e.getZ()) : new Vec3(e.getX(), e.getY(), c);
            if (level.noCollision(e, e.getBoundingBox().move(to.subtract(e.position())))) {
                if (e instanceof ServerPlayer sp) sp.connection.teleport(to.x, to.y, to.z, sp.getYRot(), sp.getXRot());
                else e.teleportTo(to.x, to.y, to.z);
                return;
            }
        }
    }
}
