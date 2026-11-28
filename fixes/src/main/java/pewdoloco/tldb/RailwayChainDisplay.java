package pewdoloco.tldb;

import com.mojang.math.Transformation;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import pewdoloco.tldb.mixin.RailwayDisplayAccessor;

/** The visual belongs to the live coupling and is never serialized. */
public final class RailwayChainDisplay extends Display.BlockDisplay {
    private final UUID ahead;
    private final UUID behind;

    RailwayChainDisplay(ServerLevel level, AbstractMinecart leader, AbstractMinecart follower) {
        super(EntityType.BLOCK_DISPLAY, level);
        ahead = leader.getUUID();
        behind = follower.getUUID();
        var options = new CompoundTag();
        options.put("block_state", NbtUtils.writeBlockState(Blocks.CHAIN.defaultBlockState()
                .setValue(ChainBlock.AXIS, Direction.Axis.Y)));
        options.putInt("teleport_duration", 2);
        options.putInt("interpolation_duration", 2);
        options.putFloat("width", 2.0f);
        options.putFloat("height", 1.0f);
        readAdditionalSaveData(options);
        update(leader, follower);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    boolean joins(AbstractMinecart leader) {
        return ahead.equals(leader.getUUID());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (!(level.getEntity(ahead) instanceof AbstractMinecart leader)
                || !(level.getEntity(behind) instanceof AbstractMinecart follower)
                || !RailwayCouplings.linked(leader, follower)
                || !GameplayModules.enabled(level, "#railway")) {
            discard();
            return;
        }
        update(leader, follower);
    }

    private void update(AbstractMinecart leader, AbstractMinecart follower) {
        Vec3 between = leader.position().subtract(follower.position());
        double distance = between.length();
        if (distance < 1.0e-5) return;
        Vec3 unit = between.scale(1 / distance);
        Vec3 start = follower.position().add(unit.scale(0.45)).add(0, 0.27, 0);
        setPos(start.x, start.y, start.z);
        Vector3f axis = new Vector3f((float) unit.x, (float) unit.y, (float) unit.z);
        Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), axis);
        Vector3f origin = rotation.transform(new Vector3f(-0.24f, 0, -0.24f));
        var access = (RailwayDisplayAccessor) (Object) this;
        access.tldb$transform(new Transformation(origin, rotation,
                new Vector3f(0.48f, (float) Math.max(0.04, distance - 0.90), 0.48f), null));
    }
}
