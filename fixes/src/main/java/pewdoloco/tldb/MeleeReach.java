package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Удар в ближнем бою проходит только по свободной линии «глаза → цель»; сквозными считаются лишь окно двери (верхняя половина) и железные прутья. */
public final class MeleeReach {
    private MeleeReach() {}

    public static boolean clear(Mob attacker, LivingEntity target) {
        Level level = attacker.level();
        Vec3 from = attacker.getEyePosition();
        return !blocked(level, from, target.getEyePosition())
                || !blocked(level, from, target.position().add(0, target.getBbHeight() * 0.5, 0));
    }

    private static boolean blocked(Level level, Vec3 from, Vec3 to) {
        return BlockGetter.traverseBlocks(from, to, level, (lvl, pos) -> hits(lvl, pos, from, to) ? Boolean.TRUE : null, lvl -> Boolean.FALSE);
    }

    private static boolean hits(Level level, BlockPos pos, Vec3 from, Vec3 to) {
        BlockState state = level.getBlockState(pos);
        if (isOpening(state)) return false;
        VoxelShape shape = state.getCollisionShape(level, pos);
        return !shape.isEmpty() && shape.clip(from, to, pos) != null;
    }

    private static boolean isOpening(BlockState state) {
        if (state.getBlock() instanceof DoorBlock) return state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER;
        return state.is(Blocks.IRON_BARS);
    }
}
