package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Обычные криперы подчиняются скрытности Attract to Sound, как все мобы (темнота, присед, окружение).
 * Исключение — паразиты (тег tldb.parasite): крошечный невидимый наездник должен реагировать на игрока вплотную
 * (плейтест 6, 17 окт). Раньше в обход скрытности был весь minecraft:creeper (stealthBypassMobIds).
 */
@Mixin(targets = "com.example.soundattract.config.SoundAttractConfig", remap = false)
public abstract class SoundAttractParasiteStealthMixin {
    @Inject(method = "isStealthBypassed", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$parasitesBypass(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity != null && entity.getTags().contains("tldb.parasite")) cir.setReturnValue(true);
    }
}
