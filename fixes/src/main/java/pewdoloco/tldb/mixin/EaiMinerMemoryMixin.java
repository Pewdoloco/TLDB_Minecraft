package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import pewdoloco.tldb.PlacedBlocks;

import java.util.List;

/**
 * Шахтёр Enhanced AI копает, только пока у него есть цель; скрытность Attract to Sound снимает её через ~10 с без
 * прямой видимости. Даём память: ещё 30 с он идёт за тем, кого преследовал, — но по памяти ломает только блоки,
 * недавно поставленные игроками (баррикады), а не толщу породы. Пока видит цель — роет напрямик.
 */
@Mixin(targets = "insane96mcp.enhancedai.module.mobs.miner.MineTowardsTargetGoal", remap = false)
public abstract class EaiMinerMemoryMixin {
    @Shadow(remap = false) @Final private Mob miner;
    @Shadow(remap = false) @Final private List<BlockPos> targetBlocks;

    @Unique private static final int TLDB_MEMORY_TICKS = 600;
    @Unique private static final double TLDB_MEMORY_RANGE_SQR = 48 * 48;
    @Unique private LivingEntity tldb$remembered;
    @Unique private long tldb$seenAt;
    @Unique private boolean tldb$fromMemory;

    @Redirect(method = "*", remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getTarget()Lnet/minecraft/world/entity/LivingEntity;", remap = false))
    private LivingEntity tldb$targetOrMemory(Mob mob) {
        LivingEntity real = mob.getTarget();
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

    @ModifyReturnValue(method = "canBreakBlock", at = @At("RETURN"), remap = false)
    private boolean tldb$onlyBarricadesFromMemory(boolean can) {
        if (!can || !tldb$fromMemory) return can;
        return !targetBlocks.isEmpty() && PlacedBlocks.isRecent(miner.level(), targetBlocks.get(0));
    }
}
