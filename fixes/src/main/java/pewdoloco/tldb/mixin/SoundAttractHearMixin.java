package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.MinerSenses;

/** Каждый звук, который регистрирует Attract to Sound (включая голосовой чат), слышат и «бдительные» шахтёры. */
@Mixin(targets = "com.example.soundattract.tracking.SoundTracker", remap = false)
public abstract class SoundAttractHearMixin {
    @Inject(method = "addSound(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/core/BlockPos;Ljava/lang/String;DDILjava/lang/String;)V",
            at = @At("HEAD"), remap = false)
    private static void tldb$minersHear(SoundEvent sound, BlockPos pos, String dimension, double range, double weight,
                                        int lifetime, String soundId, CallbackInfo ci) {
        MinerSenses.onSound(dimension, pos, range, weight, soundId);
    }
}
