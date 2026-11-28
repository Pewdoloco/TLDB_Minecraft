package pewdoloco.tldb.mixin.client;

import com.mojang.blaze3d.audio.Library;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.client.AudioDiagnostics;

@Mixin(value = Library.class, remap = false)
public abstract class AudioDeviceWatchMixin {
    @Shadow private long currentDevice;
    @Shadow public abstract String getCurrentDeviceName();

    @Inject(method = "init", at = @At("RETURN"))
    private void tldb$device(String name, boolean hrtf, CallbackInfo ci) {
        AudioDiagnostics.initialized(currentDevice, getCurrentDeviceName(), hrtf);
    }
}
