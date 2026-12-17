package pewdoloco.tldb.mixin.client;

import com.mojang.blaze3d.audio.Library;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.client.AudioDiagnostics;

import java.nio.IntBuffer;

@Mixin(value = Library.class, remap = false)
public abstract class AudioDeviceWatchMixin {
    @Shadow private long currentDevice;
    @Shadow public abstract String getCurrentDeviceName();
    @Unique private boolean tldb$hrtfAvailable;

    // Query before another injector can leave context attributes in a popped
    // stack frame: LWJGL's query wrappers themselves use that same stack.
    @Inject(method = "init", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/audio/Library;setHrtf(Z)V", shift = At.Shift.AFTER), require = 1)
    private void tldb$hrtfSupport(String name, boolean requested, CallbackInfo ci) {
        tldb$hrtfAvailable = org.lwjgl.openal.ALC10.alcIsExtensionPresent(currentDevice, "ALC_SOFT_HRTF")
                && org.lwjgl.openal.ALC10.alcGetInteger(currentDevice,
                org.lwjgl.openal.SOFTHRTF.ALC_NUM_HRTF_SPECIFIERS_SOFT) > 0;
    }

    // BUG-0027 / TASK-0037: the first context otherwise resets the earlier
    // device HRTF request. Keep all other context attributes, including SPR's.
    @ModifyArgs(method = "init", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/openal/ALC10;alcCreateContext(JLjava/nio/IntBuffer;)J"), require = 1)
    private void tldb$contextHrtf(Args args, String name, boolean requested) {
        if (!tldb$hrtfAvailable) return;
        IntBuffer original = args.get(1);
        if (original == null) return;
        IntBuffer input = original.duplicate();
        int count = input.remaining();
        // A previous injector may have popped its MemoryStack frame already.
        // Copy to heap BEFORE allocating output, which could alias that memory.
        int[] values = new int[count + 3];
        input.get(values, 0, count);
        int end = 0;
        boolean found = false;
        while (end < count && values[end] != 0) {
            if (end + 1 >= count) return;
            if (values[end] == org.lwjgl.openal.SOFTHRTF.ALC_HRTF_SOFT) {
                values[end + 1] = requested ? 1 : 0;
                found = true;
            }
            end += 2;
        }
        if (end >= count) return;
        if (!found) {
            values[end++] = org.lwjgl.openal.SOFTHRTF.ALC_HRTF_SOFT;
            values[end++] = requested ? 1 : 0;
        }
        values[end] = 0;
        IntBuffer attributes = org.lwjgl.system.MemoryStack.stackGet().mallocInt(end + 1);
        attributes.put(values, 0, end + 1).flip();
        args.set(1, attributes);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void tldb$device(String name, boolean hrtf, CallbackInfo ci) {
        AudioDiagnostics.initialized(currentDevice, getCurrentDeviceName(), hrtf);
    }
}
