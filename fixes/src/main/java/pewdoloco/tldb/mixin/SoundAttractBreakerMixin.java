package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.PlacedBlocks;

import java.util.List;

/** «Копать к звуку» (Attract to Sound): цель не видна — ломать можно только баррикады игроков, не толщу породы. */
@Mixin(targets = "com.example.soundattract.ai.BlockBreakerPosGoal", remap = false)
public abstract class SoundAttractBreakerMixin {
    @Shadow(remap = false) @Final private Mob miner;
    @Shadow(remap = false) @Final private List<BlockPos> targetBlocks;

    @ModifyReturnValue(method = "canBreakBlock", at = @At("RETURN"), remap = false)
    private boolean tldb$onlyBarricades(boolean can) {
        return can && !targetBlocks.isEmpty() && PlacedBlocks.isRecent(miner.level(), targetBlocks.get(0));
    }
}
