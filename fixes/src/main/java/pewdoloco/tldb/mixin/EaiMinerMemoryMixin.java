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
        List<List<BlockPos>> plans = new ArrayList<>();
        if (hx * hx + hz * hz < 1.0) {
            if (dy > 0) plans.add(List.of(feet.above(2)));
            else if (dy < 0) plans.add(List.of(feet.below()));
        } else {
            Direction ax = hx >= 0 ? Direction.EAST : Direction.WEST;
            Direction az = hz >= 0 ? Direction.SOUTH : Direction.NORTH;
            boolean xFirst = Math.abs(hx) >= Math.abs(hz);
            Direction first = xFirst ? ax : az;
            Direction second = xFirst ? az : ax;
            double secondPart = xFirst ? Math.abs(hz) : Math.abs(hx);
            plans.add(tldb$step(feet, first, dy));
            if (secondPart >= 0.5) plans.add(tldb$step(feet, second, dy));
        }
        Level level = miner.level();
        boolean open = false;
        for (List<BlockPos> plan : plans) {
            List<BlockPos> solid = new ArrayList<>();
            boolean blocked = false;
            for (BlockPos pos : plan) {
                BlockState state = level.getBlockState(pos);
                if (state.getCollisionShape(level, pos).isEmpty()) continue;
                if (!tldb$breakable(level, pos, state)) { blocked = true; break; }
                solid.add(pos);
            }
            if (blocked) continue;
            if (solid.isEmpty()) { open = true; continue; }
            targetBlocks.addAll(solid);
            tldb$forward = true;
            ci.cancel();
            return;
        }
        // Ход вперёд уже свободен — шагать, а не рыть потолок и пол лучами EAI.
        if (open) ci.cancel();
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
