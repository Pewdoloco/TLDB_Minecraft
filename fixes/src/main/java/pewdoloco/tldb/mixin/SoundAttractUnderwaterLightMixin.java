package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.UnderwaterHandLight;

/** TASK-0029: filter only ATS's per-hand emission; preserve its other visibility factors. */
@Mixin(targets = "com.example.soundattract.event.StealthDetectionEvents", remap = false)
public abstract class SoundAttractUnderwaterLightMixin {
    @WrapOperation(method = "getRealisticStealthDetectionRange(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Mob;Lnet/minecraft/world/level/Level;)D",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I", remap = false),
            remap = false, require = 1, expect = 1, allow = 1)
    private static int tldb$underwaterHandEmission(BlockState state, BlockGetter level, BlockPos pos,
                                                  Operation<Integer> original,
                                                  @Local(argsOnly = true) Player player, @Local ItemStack stack) {
        if (player != null && UnderwaterHandLight.submerged(player) && !UnderwaterHandLight.allowed(stack)) return 0;
        return original.call(state, level, pos);
    }
}
