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
 * Обход препятствий. Enhanced AI роет только по прямой к цели: упёрся в железную дверь/решётку — выкопал то, что мог,
 * и стоит («ступор», его можно безнаказанно бить); а по уступам его навигация иногда бегает на месте. Если Cave Dweller
 * в погоне и 3 с не приближается к цели (при наличии пути — 6 с), выбираем обычный блок перед ним и по бокам препятствия (±1, ±2) на его высоту и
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
    @Unique private int tldb$digTicks, tldb$digTotal, tldb$noProgress;
    @Unique private double tldb$bestDist = Double.MAX_VALUE;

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
        if (target == null || !chasing || !tool.is(ItemTags.PICKAXES) || distanceToSqr(target) > 24 * 24) {
            tldb$cancel();
            tldb$noProgress = 0;
            tldb$bestDist = Double.MAX_VALUE;
            tldb$state("idle");
            return;
        }

        if (tldb$digPos != null) {
            tldb$continueDig(level, tool);
            return;
        }

        // «Застрял» = 3 с не приближается к цели (стоит у двери или бегает по уступам на месте).
        if (tickCount % 20 != 0) return;
        double dist = distanceTo(target);
        if (dist < tldb$bestDist - 0.5) {
            tldb$bestDist = dist;
            tldb$noProgress = 0;
            tldb$state("moving");
            return;
        }
        if (++tldb$noProgress < 3) {
            tldb$state("waiting");
            return;
        }
        // Путь есть и застрял недавно — даём его навигации ещё время; дольше 6 с — копаем в любом случае.
        if (tldb$noProgress < 6) {
            Path path = getNavigation().createPath(target, 0);
            if (path != null && path.canReach()) {
                tldb$state("waiting");
                return;
            }
        }

        BlockPos pick = tldb$pickBlock(level, target, tool);
        if (pick == null) {
            tldb$state("nothing");
            return;
        }
        BlockState state = level.getBlockState(pick);
        float speed = Math.max(1f, tool.getDestroySpeed(state));
        tldb$digTotal = Math.max(5, (int) Math.ceil(state.getDestroySpeed(level, pick) * 30f / speed * 1.25f));
        tldb$digTicks = 0;
        tldb$digPos = pick;
        tldb$state("digging");
    }

    /** Для /function tldb:debug/dweller: состояние обхода. */
    @Unique
    private void tldb$state(String state) {
        for (String s : new String[]{"idle", "moving", "waiting", "digging", "nothing"}) {
            if (s.equals(state)) addTag("tldb.bp_" + s);
            else removeTag("tldb.bp_" + s);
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
            tldb$noProgress = 3; // сразу ищем следующий блок или идём, если путь открылся
            tldb$bestDist = Double.MAX_VALUE;
        }
    }

    @Unique
    private void tldb$cancel() {
        if (tldb$digPos != null) level().destroyBlockProgress(getId(), tldb$digPos, -1);
        tldb$digPos = null;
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
