package pewdoloco.tldb.mixin;

import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.MinerSenses;

/**
 * Attract to Sound отменяет новую цель, если игрока не видно сквозь стены. Шахтёр, который услышал игрока
 * или учуял его вплотную ({@link MinerSenses}), должен получить цель именно сквозь стену — пропускаем эту проверку.
 * Снимать цель через ~10 с без видимости Attract to Sound по-прежнему будет.
 */
@Mixin(targets = "com.example.soundattract.event.StealthDetectionEvents", remap = false)
public abstract class SoundAttractForcedTargetMixin {
    @Inject(method = "onMobAttemptTarget", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$letMinersSense(LivingChangeTargetEvent event, CallbackInfo ci) {
        if (MinerSenses.isForcing()) ci.cancel();
    }
}
