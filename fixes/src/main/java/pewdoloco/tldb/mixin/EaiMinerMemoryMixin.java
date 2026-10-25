package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.MinerFlag;
import pewdoloco.tldb.MinersWatch;
import pewdoloco.tldb.PlacedBlocks;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Цель Enhanced AI «копать к цели».
 * <ul>
 *   <li><b>Обычные шахтёры</b>: копают, только пока есть настоящая цель (видят игрока, услышали его в бдительности
 *       или учуяли вплотную — см. {@code MinerSenses}). Блоки выбирают «ходом»: сначала клетки прямо перед собой
 *       (голова, ноги; вверх/вниз — ступенькой), чтобы пройти дальше, а не лучами к глазам игрока в потолок и пол.</li>
 *   <li><b>Cave Dweller</b>: как раньше — память цели 30 с; по памяти ломает только недавние баррикады игроков.</li>
 * </ul>
 */
@Mixin(targets = "insane96mcp.enhancedai.module.mobs.miner.MineTowardsTargetGoal", remap = false)
public abstract class EaiMinerMemoryMixin {
    @Shadow(remap = false) @Final private Mob miner;
    @Shadow(remap = false) @Final private List<BlockPos> targetBlocks;
    @Shadow(remap = false) @Final private double reachDistance;
    @Shadow(remap = false) private LivingEntity target;

    @Shadow(remap = false)
    private ItemStack getToolStack() {
        throw new AssertionError();
    }

    @Unique private static final int TLDB_MEMORY_TICKS = 600;
    @Unique private static final double TLDB_MEMORY_RANGE_SQR = 48 * 48;
    @Unique private static final TagKey<Block> TLDB_BLACKLIST =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("enhancedai", "miner_blacklist"));
    @Unique private LivingEntity tldb$remembered;
    @Unique private long tldb$seenAt;
    @Unique private boolean tldb$fromMemory;
    @Unique private long tldb$pathCheckedAt = -100;
    @Unique private boolean tldb$walkable;
    @Unique private boolean tldb$forward;
    @Shadow(remap = false) private BlockState blockState;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void tldb$markMiner(Mob mob, CallbackInfo ci) {
        ((MinerFlag) mob).tldb$markMiner();
    }

    @Redirect(method = "*", remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getTarget()Lnet/minecraft/world/entity/LivingEntity;", remap = false))
    private LivingEntity tldb$targetOrMemory(Mob mob) {
        LivingEntity real = mob.getTarget();
        if (!(mob instanceof CaveDwellerEntity)) return real;
        long now = mob.level().getGameTime();
        if (real != null) {
            tldb$remembered = real;
            tldb$seenAt = now;
            tldb$fromMemory = false;
            return real;
        }
        LivingEntity mem = tldb$remembered;
        if (mem != null && mem.isAlive() && mem.level() == mob.level() && now - tldb$seenAt <= TLDB_MEMORY_TICKS
                && mob.distanceToSqr(mem) <= TLDB_MEMORY_RANGE_SQR
                && !(mem instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            tldb$fromMemory = true;
            return mem;
        }
        tldb$remembered = null;
        tldb$fromMemory = false;
        return null;
    }

    /**
     * Cave Dweller: копать только пока к цели правда не пройти (его навигация умеет ползти в низкие ходы).
     * Иначе цель копания с приоритетом 0 держит движение — он стоит «турелью» и роет всё вокруг, не нападая.
     * Ударили и игрок в 3 блоках — не копает, а бьёт.
     */
    @ModifyReturnValue(method = {"canUse", "canContinueToUse"}, at = @At("RETURN"), remap = false)
    private boolean tldb$dwellerDigsOnlyWhenBlocked(boolean ok) {
        if (!ok || !(miner instanceof CaveDwellerEntity)) return ok;
        LivingEntity target = miner.getTarget();
        if (target == null) target = tldb$remembered;
        if (target == null) return false;
        if (miner.getTags().contains("tldb.provoked") && miner.distanceToSqr(target) < 3 * 3) return false;
        long now = miner.level().getGameTime();
        if (now - tldb$pathCheckedAt >= 10) {
            tldb$pathCheckedAt = now;
            Path path = miner.getNavigation().createPath(target, 0);
            tldb$walkable = path != null && path.canReach();
        }
        return !tldb$walkable;
    }

    /**
     * Обычный шахтёр: Enhanced AI считает моба «застрявшим», как только тот 3 с не сдвинулся, — и запускает копание
     * даже когда путь уже открыт. Копание держит движение, ломать нечего — моб стоит вечно. Поэтому:
     * не копать, пока до цели можно дойти пешком, и 1 с не перезапускать копание после пустого запуска.
     */
    @ModifyReturnValue(method = "canUse", at = @At("RETURN"), remap = false)
    private boolean tldb$minerDigsOnlyWhenBlocked(boolean ok) {
        if (!ok || miner instanceof CaveDwellerEntity) return ok;
        long now = miner.level().getGameTime();
        if (now < tldb$cooldownUntil) return false;
        LivingEntity t = miner.getTarget();
        if (t == null) return ok;
        if (now - tldb$pathCheckedAt >= 10) {
            tldb$pathCheckedAt = now;
            Path p = miner.getNavigation().createPath(t, 0);
            tldb$walkable = p != null && p.canReach();
        }
        return !tldb$walkable;
    }

    @Inject(method = "start", at = @At("TAIL"), remap = false)
    private void tldb$cooldownIfNothing(CallbackInfo ci) {
        if (!(miner instanceof CaveDwellerEntity) && targetBlocks.isEmpty())
            tldb$cooldownUntil = miner.level().getGameTime() + 20;
    }

    @Unique private long tldb$cooldownUntil;

    @ModifyReturnValue(method = "canBreakBlock", at = @At("RETURN"), remap = false)
    private boolean tldb$onlyBarricadesFromMemory(boolean can) {
        if (!can || !tldb$fromMemory) return can;
        return !targetBlocks.isEmpty() && PlacedBlocks.isRecent(miner.level(), targetBlocks.get(0));
    }

    /**
     * Обычный шахтёр роет ход: клетки перед собой по направлению к цели. Цель выше — ступенька вверх
     * (место над своей головой, затем голова и ноги на ступень выше), ниже — ступенька вниз, прямо над/под — вертикально.
     * Если по основной оси путь закрыт неломаемым или там уже пусто — пробует вторую ось; не вышло — исходный выбор EAI.
     */
    @Inject(method = "fillTargetBlocks", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$digForward(CallbackInfo ci) {
        tldb$forward = false;
        if (miner instanceof CaveDwellerEntity || target == null || miner.getBbHeight() > 2.0F) return;
        BlockPos feet = miner.blockPosition();
        int dy = Mth.floor(target.getY() + 0.2) - feet.getY(); // на плите/ступеньке — ещё «тот же уровень»
        double hx = target.getX() - miner.getX();
        double hz = target.getZ() - miner.getZ();
        // Направления по очереди; на одном уровне с целью смотрим вперёд до 3 клеток (ближайшая стена в досягаемости).
        List<Direction> dirs = new ArrayList<>();
        List<BlockPos> vertical = null;
        if (hx * hx + hz * hz < 1.0) {
            if (dy > 0) vertical = List.of(feet.above(2));
            else if (dy < 0) vertical = List.of(feet.below());
        } else {
            Direction ax = hx >= 0 ? Direction.EAST : Direction.WEST;
            Direction az = hz >= 0 ? Direction.SOUTH : Direction.NORTH;
            boolean xFirst = Math.abs(hx) >= Math.abs(hz);
            dirs.add(xFirst ? ax : az);
            if ((xFirst ? Math.abs(hz) : Math.abs(hx)) >= 0.5) dirs.add(xFirst ? az : ax);
        }
        Level level = miner.level();
        if (vertical != null) {
            int r = tldb$tryPlan(level, vertical);
            if (r > 0) { tldb$forward = true; ci.cancel(); }
            return;
        }
        if (dy != 0) dirs = tldb$stairOrder(level, feet, dirs, dy);
        Direction openDir = null;
        for (Direction dir : dirs) {
            int maxK = dy == 0 ? 3 : 1;
            BlockPos from = feet;
            for (int k = 1; k <= maxK; k++) {
                int r = tldb$tryPlan(level, tldb$step(from, dir, dy));
                if (r > 0) { tldb$forward = true; tldb$openSince = -1; ci.cancel(); return; }
                if (r < 0) break;           // неломаемое или вне досягаемости — дальше по этой оси не смотрим
                if (k == 1) openDir = dir;
                from = from.relative(dir);
            }
            if (openDir != null) break;     // по этой оси можно шагать — вбок не роем
        }
        if (openDir == null) return; // всё закрыто неломаемым — исходный выбор EAI
        // Перед собой свободно, ломать в досягаемости нечего — шагнуть вперёд. Цель копания держит движение,
        // поэтому шаг делаем сами. Не сдвинулся за 2 с — отдаём выбор блоков Enhanced AI (без вечной петли).
        long now = level.getGameTime();
        if (!feet.equals(tldb$openPos) || tldb$openSince < 0) { tldb$openPos = feet; tldb$openSince = now; }
        if (tldb$openSince >= 0 && now - tldb$openSince > 40) return;
        BlockPos next = feet.relative(openDir);
        if (dy <= -1) next = next.below();
        else if (dy >= 1) next = next.above();
        miner.getNavigation().moveTo(next.getX() + 0.5, next.getY(), next.getZ() + 0.5, 1.0);
        ci.cancel();
    }

    /**
     * Лестница: сначала направления, где после шага есть пол (вверх — сама ступень, вниз — площадка на ступень ниже):
     * к цели, затем вбок от неё. Потом — к цели без пола (как раньше: вниз спрыгнет). Вбок без пола — никогда.
     */
    @Unique
    private static List<Direction> tldb$stairOrder(Level level, BlockPos feet, List<Direction> main, int dy) {
        List<Direction> cand = new ArrayList<>(main);
        Direction p = main.get(0);
        for (Direction side : new Direction[]{p.getClockWise(), p.getCounterClockWise()})
            if (!cand.contains(side)) cand.add(side);
        List<Direction> supported = new ArrayList<>();
        List<Direction> rest = new ArrayList<>();
        for (Direction d : cand) {
            BlockPos f = feet.relative(d);
            BlockPos floor = dy > 0 ? f : f.below(2);
            boolean hasFloor = !level.getBlockState(floor).getCollisionShape(level, floor).isEmpty();
            if (hasFloor) supported.add(d);
            else if (main.contains(d)) rest.add(d);
        }
        supported.addAll(rest);
        return supported;
    }

    @Unique private BlockPos tldb$openPos;
    @Unique private long tldb$openSince = -1;

    /** 1 — добавлены блоки для копания; 0 — всё свободно; -1 — путь закрыт неломаемым или вне досягаемости. */
    @Unique
    private int tldb$tryPlan(Level level, List<BlockPos> plan) {
        List<BlockPos> solid = new ArrayList<>();
        for (BlockPos pos : plan) {
            BlockState state = level.getBlockState(pos);
            if (state.getCollisionShape(level, pos).isEmpty()) continue;
            if (!tldb$breakable(level, pos, state)) return -1;
            solid.add(pos);
        }
        if (solid.isEmpty()) return 0;
        targetBlocks.addAll(solid);
        return 1;
    }

    /** Наблюдение (miners_watch): какой блок сломан и как выбран. */
    @Inject(method = "tick", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/level/Level;destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;)Z"))
    private void tldb$reportBreak(CallbackInfo ci) {
        if (!targetBlocks.isEmpty() && MinersWatch.isWatchedMiner(miner))
            MinersWatch.reportBreak(miner, targetBlocks.get(0), blockState, tldb$forward ? "ход вперёд" : "лучи EAI");
    }

    @Unique
    private static List<BlockPos> tldb$step(BlockPos feet, Direction dir, int dy) {
        BlockPos f = feet.relative(dir);
        if (dy >= 1) return List.of(feet.above(2), f.above(2), f.above());
        if (dy <= -1) return List.of(f.above(), f, f.below());
        return List.of(f.above(), f);
    }

    @Unique
    private boolean tldb$breakable(Level level, BlockPos pos, BlockState state) {
        if (state.getDestroySpeed(level, pos) < 0 || state.hasBlockEntity() || state.is(TLDB_BLACKLIST)) return false;
        if (miner.distanceToSqr(Vec3.atCenterOf(pos)) > reachDistance * reachDistance) return false;
        return !state.requiresCorrectToolForDrops() || getToolStack().isCorrectToolForDrops(state);
    }
}
