package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;
import pt.gif.cave_dweller.entity.MovementState;
import pt.gif.cave_dweller.util.PathUtils;

/** TASK-0020: physical posture selection only. No path search, movement, mining or dev dependency. */
public final class DwellerPosture {
    private static final MovementState[] POSTURES = {
            MovementState.STANDING, MovementState.CROUCHING, MovementState.CRAWLING};

    private DwellerPosture() {}

    public record Choice(MovementState state, boolean forwardClear) {}

    public static EntityDimensions dimensions(CaveDwellerEntity mob, MovementState state) {
        // Match CaveDwellerEntity.getDefaultDimensions and LivingEntity.getDimensions.
        EntityDimensions base = switch (state) {
            case CROUCHING -> EntityDimensions.fixed(.5f, 1.7f);
            case CRAWLING -> EntityDimensions.fixed(.5f, .5f);
            default -> mob.getType().getDimensions().scale(mob.getAgeScale());
        };
        return base.scale(mob.getScale());
    }

    public static boolean clear(CaveDwellerEntity mob, MovementState state, Vec3 feet) {
        AABB box = dimensions(mob, state).makeBoundingBox(feet);
        return !mob.level().getBlockCollisions(mob, box).iterator().hasNext();
    }

    private static Vec3 nodeFeet(CaveDwellerEntity mob, BlockPos node) {
        // Native support height handles shapes extending above one block (closed gates).
        double floor = mob.level().getBlockState(node.below()).getCollisionShape(mob.level(), node.below()).isEmpty()
                ? node.getY() : WalkNodeEvaluator.getFloorLevel(mob.level(), node);
        return new Vec3(node.getX() + .5, floor, node.getZ() + .5);
    }

    private static boolean flatSegmentClear(CaveDwellerEntity mob, MovementState state, Vec3 a, Vec3 b) {
        // A step follows the native axis resolver, not a diagonal interpolation. Check its
        // support-height endpoints here; Entity.move still resolves every actual movement.
        if (Math.abs(a.y - b.y) > 1.0e-7) return true;
        int steps = Math.max(1, (int) Math.ceil(a.distanceTo(b) / .125));
        if (steps > 24) return false; // Never grow the original adjacent-node lookahead into a world scan.
        for (int i = 1; i < steps; i++) if (!clear(mob, state, a.lerp(b, (double) i / steps))) return false;
        return true;
    }

    public static Choice choose(CaveDwellerEntity mob, Path path) {
        BlockPos previous = path == null ? null : PathUtils.getNodePosAtOffset(path, -1);
        BlockPos next = path == null ? null : PathUtils.getNodePosAtOffset(path, 0);
        if (previous == null) previous = mob.blockPosition();
        if (next == null) next = mob.blockPosition();
        Vec3 a = nodeFeet(mob, previous), b = nodeFeet(mob, next);
        for (MovementState state : POSTURES) {
            if (clear(mob, state, mob.position()) && clear(mob, state, a) && clear(mob, state, b)
                    && flatSegmentClear(mob, state, a, b)) return new Choice(state, true);
        }
        // No body fits the route: keep the current safe posture. This is an obstruction,
        // not permission to stand/teleport/change navigation or disable physical collision.
        MovementState current = mob.getMovementState();
        if (clear(mob, current, mob.position())) return new Choice(current, false);
        for (MovementState state : POSTURES)
            if (clear(mob, state, mob.position())) return new Choice(state, false);
        return new Choice(current, false);
    }

    public static boolean expands(CaveDwellerEntity mob, MovementState requested) {
        EntityDimensions from = dimensions(mob, mob.getMovementState()), to = dimensions(mob, requested);
        return to.width() > from.width() || to.height() > from.height();
    }
}
