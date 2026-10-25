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
 * в погоне и 3 с не приближается к цели (при наличии пути — 6 с), роем ход для себя: обычный блок вплотную к нему (потом — через
 * клетку), ближе к цели, чем он сам, и ломаем со скоростью железной кирки (как шахтёры EAI). Укреплённые (enhancedai:miner_blacklist), блоки с содержимым
 * фонари и то, что кирка не берёт, — не трогаем. Без кирки (оберег фонаря) не копает.
 */
@Mixin(value = CaveDwellerEntity.class, remap = false)
public abstract class CaveDwellerBypassMixin extends Monster {
    @Unique private static final TagKey<Block> TLDB_BLACKLIST = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("enhancedai", "miner_blacklist"));
    @Unique private static final TagKey<Block> TLDB_WARD = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("tldb", "ward_lights"));
    @Unique private static final TagKey<Block> TLDB_WARD_SOUL = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("tldb", "ward_soul_lights"));
    @Unique private static final double TLDB_REACH_SQR = 4.5 * 4.5;
    @Unique private BlockPos tldb$digPos;
    @Unique private int tldb$digTicks, tldb$digTotal, tldb$noProgress, tldb$nothingSecs;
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
            // Ломать нечего — убежище целиком укреплено. 10 с подряд — «крепость устояла»: уходит (его ролл FLEE).
            if (++tldb$nothingSecs >= 10) {
                ((CaveDwellerEntity) (Object) this).currentRoll = Roll.FLEE;
                tldb$nothingSecs = 0;
                tldb$state("fleeing");
            } else {
                tldb$state("nothing");
            }
            return;
        }
        tldb$nothingSecs = 0;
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
        for (String s : new String[]{"idle", "moving", "waiting", "digging", "nothing", "fleeing"}) {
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

    /**
     * Ход для себя: сначала клетки вплотную к нему (3×3, на высоту его роста; уровень ног — в приоритете: лаз 1×1, он ползёт),
     * ближе к цели, чем он сам; если там ломать
     * нечего — клетки через одну (5×5), но только те, к которым он может подойти (рядом с ним есть свободная клетка).
     * Не ломаем то, до чего он лишь дотягивается через щель (иначе он «разбирает» стены вокруг игрока).
     */
    @Unique
    private BlockPos tldb$pickBlock(Level level, LivingEntity target, ItemStack tool) {
        BlockPos near = tldb$pickRing(level, target, tool, 1);
        return near != null ? near : tldb$pickRing(level, target, tool, 2);
    }

    @Unique
    private BlockPos tldb$pickRing(Level level, LivingEntity target, ItemStack tool, int ring) {
        BlockPos base = blockPosition();
        Vec3 aim = target.position().add(0, 1, 0);
        double myDist = position().add(0, 1, 0).distanceToSqr(aim);
        int dy = (int) Math.signum(Math.floor(target.getY()) - base.getY());
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-ring, Math.min(0, dy), -ring), base.offset(ring, 2 + Math.max(0, dy), ring))) {
            if (ring == 2 && Math.max(Math.abs(p.getX() - base.getX()), Math.abs(p.getZ() - base.getZ())) < 2) continue;
            Vec3 c = Vec3.atCenterOf(p);
            double toTarget = c.distanceToSqr(aim);
            if (toTarget >= myDist || distanceToSqr(c) > TLDB_REACH_SQR) continue;
            BlockState state = level.getBlockState(p);
            if (!tldb$breakable(level, p, state, tool)) continue;
            if (ring == 1 ? !tldb$exposed(level, p) : !tldb$touchesFreeNear(level, p, base)) continue;
            // Он умеет ползти в лаз высотой 1: блок на уровне ног — в первую очередь, выше — только если иначе никак.
            int height = Math.abs(p.getY() - (base.getY() + Math.min(0, dy)));
            double score = toTarget + 0.5 * distanceToSqr(c) + 6.0 * height;
            if (score < bestScore) {
                bestScore = score;
                best = p.immutable();
            }
        }
        return best;
    }

    /** Есть ли у блока свободная соседняя клетка, которая сама вплотную к Cave Dweller (в его кольце 3×3). */
    @Unique
    private static boolean tldb$touchesFreeNear(Level level, BlockPos pos, BlockPos base) {
        for (Direction d : Direction.values()) {
            BlockPos n = pos.relative(d);
            if (Math.max(Math.abs(n.getX() - base.getX()), Math.abs(n.getZ() - base.getZ())) <= 1
                    && level.getBlockState(n).getCollisionShape(level, n).isEmpty()) return true;
        }
        return false;
    }

    @Unique
    private static boolean tldb$exposed(Level level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            if (level.getBlockState(pos.relative(d)).getCollisionShape(level, pos.relative(d)).isEmpty()) return true;
        }
        return false;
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
