package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * «Зов тьмы» складов Сердец горы (HeartStashes, звук tldb:heart_stash) не глушится камнем: тьма слышит Сердце,
 * а не звук. Без этого Attract to Sound срезает дальность ~15% за каждый блок камня, и из закрытой комнаты зов
 * на 96 блоков не доходил ни до кого.
 */
@Mixin(targets = "com.example.soundattract.tracking.SoundTracker", remap = false)
public abstract class HeartCallUnmuffledMixin {
    @Inject(method = "applyBlockMuffling", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$heartCallUnmuffled(Level level, BlockPos from, BlockPos to, double range, double weight,
                                                String soundId, boolean flag, CallbackInfoReturnable<double[]> cir) {
        if (soundId != null && soundId.contains("tldb:heart_stash")) cir.setReturnValue(new double[]{range, weight});
    }
}
