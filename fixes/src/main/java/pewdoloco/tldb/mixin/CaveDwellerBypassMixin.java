package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;
import pt.gif.cave_dweller.entity.goals.Roll;

/**
 * Обход укреплённых блоков. Enhanced AI роет только по прямой к цели: упёрся в железную дверь/решётку — выкопал то,
 * что мог, и стоит («ступор», его можно безнаказанно бить). Если Cave Dweller в погоне, пути нет, он 2 с стоит на месте
 * и Enhanced AI копать нечего — выбираем обычный блок перед ним и по бокам препятствия (±1, ±2) на его высоту и
 * ломаем со скоростью железной кирки (как шахтёры EAI). Укреплённые (enhancedai:miner_blacklist), блоки с содержимым
 * фонари и то, что кирка не берёт, — не трогаем. Без кирки (оберег фонаря) не копает.
 */
@Mixin(value = CaveDwellerEntity.class, remap = false)
public abstract class CaveDwellerBypassMixin extends Monster {
    @Unique private static final TagKey<Block> TLDB_BLACKLIST = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("enhancedai", "miner_blacklist"));
    @Unique private static final TagKey<Block> TLDB_WARD = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("tldb", "ward_lights"));
    @Unique private static final TagKey<Block> TLDB_WARD_SOUL = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("tldb", "ward_soul_lights"));
    @Unique private static final double TLDB_REACH_SQR = 4.5 * 4.5;
    @Unique private BlockPos tldb$digPos;
    @Unique private int tldb$digTicks, tldb$digTotal, tldb$stillTicks;
    @Unique private Vec3 tldb$lastPos = Vec3.ZERO;

    protected CaveDwellerBypassMixin(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private void tldb$bypass(CallbackInfo ci) {
        Level level = level();
        if (level.isClientSide) return;
        LivingEntity target = getTarget();
        ItemStack tool = getItemInHand(InteractionHand.OFF_HAND);
        boolean chasing = ((CaveDwellerEntity) (Object) this).currentRoll == Roll.CHASE || getTags().contains("tldb.provoked");
        if (target == null || !chasing || !tool.is(ItemTags.PICKAXES) || distanceToSqr(target) > 32 * 32) {
            tldb$cancel();
            return;
        }

        if (tldb$digPos != null) {
            tldb$continueDig(level, tool);
            return;
        }

        // Стоит ли он на месте?
        if (position().distanceToSqr(tldb$lastPos) < 0.25) tldb$stillTicks++;
        else tldb$stillTicks = 0;
        tldb$lastPos = position();
        if (tldb$stillTicks < 40 || tickCount % 10 != 0 || tldb$eaiMining()) return;

        Path path = getNavigation().createPath(target, 0);
        if (path != null && path.canReach()) return;

        BlockPos pick = tldb$pickBlock(level, target, tool);
        if (pick != null) {
            BlockState state = level.getBlockState(pick);
            float speed = Math.max(1f, tool.getDestroySpeed(state));
            tldb$digTotal = Math.max(5, (int) Math.ceil(state.getDestroySpeed(level, pick) * 30f / speed * 1.25f));
            tldb$digTicks = 0;
            tldb$digPos = pick;
        }
    }

    @Unique
    private void tldb$continueDig(Level level, ItemStack tool) {
        BlockState state = level.getBlockState(tldb$digPos);
        if (!tldb$breakable(level, tldb$digPos, state, tool) || distanceToSqr(Vec3.atCenterOf(tldb$digPos)) > TLDB_REACH_SQR) {
            tldb$cancel();
            return;
        }
        getNavigation().stop();
        getLookControl().setLookAt(Vec3.atCenterOf(tldb$digPos));
        if (tldb$digTicks % 5 == 0) swing(InteractionHand.MAIN_HAND);
        tldb$digTicks++;
        level.destroyBlockProgress(getId(), tldb$digPos, (int) (tldb$digTicks * 10f / tldb$digTotal) - 1);
        if (tldb$digTicks >= tldb$digTotal) {
            level.destroyBlock(tldb$digPos, true, this);
            tldb$digPos = null;
            tldb$stillTicks = 40; // сразу проверим, открылся ли путь, или ломаем следующий
        }
    }

    @Unique
    private void tldb$cancel() {
        if (tldb$digPos != null) level().destroyBlockProgress(getId(), tldb$digPos, -1);
        tldb$digPos = null;
    }

    /** Работает ли сейчас копание Enhanced AI — тогда не мешаем. */
    @Unique
    private boolean tldb$eaiMining() {
        for (WrappedGoal w : goalSelector.getAvailableGoals()) {
            if (w.isRunning() && w.getGoal().getClass().getName().endsWith(".MineTowardsTargetGoal")) return true;
        }
        return false;
    }

    /** Блок перед ним по направлению к цели и по бокам (0, +1, −1, +2, −2), на высоту 0..2; ближайший подходящий. */
    @Unique
    private BlockPos tldb$pickBlock(Level level, LivingEntity target, ItemStack tool) {
        BlockPos base = blockPosition();
        Vec3 d = target.position().subtract(position());
        Direction fwd = Math.abs(d.x) >= Math.abs(d.z) ? (d.x >= 0 ? Direction.EAST : Direction.WEST) : (d.z >= 0 ? Direction.SOUTH : Direction.NORTH);
        Direction side = fwd.getClockWise();
        for (int k : new int[]{0, 1, -1, 2, -2}) {
            for (int step = 1; step >= 0; step--) {
                for (int h = 0; h <= 2; h++) {
                    BlockPos pos = base.relative(fwd, step).relative(side, k).above(h);
                    if (step == 0 && k == 0) continue;
                    BlockState state = level.getBlockState(pos);
                    if (tldb$breakable(level, pos, state, tool) && distanceToSqr(Vec3.atCenterOf(pos)) <= TLDB_REACH_SQR) return pos;
                }
            }
        }
        return null;
    }

    @Unique
    private static boolean tldb$breakable(Level level, BlockPos pos, BlockState state, ItemStack tool) {
        if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity() || state.is(TLDB_BLACKLIST)
                || state.is(TLDB_WARD) || state.is(TLDB_WARD_SOUL)) return false;
        if (state.getCollisionShape(level, pos).isEmpty()) return false;
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0) return false;
        return !state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state);
    }
}
