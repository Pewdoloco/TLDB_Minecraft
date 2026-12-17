package pewdoloco.tldb.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * «Ухо глубин» в основной руке — вслушиваешься: все звуки, кроме каналов «Голос» и MASTER,
 * тише в {@value #TLDB_HUSH} раза. Во второй руке Ухо работает как обычно, без приглушения.
 * Действует на звуки, которые начинаются, и на длящиеся (дождь, эмбиент) при их обновлении.
 */
@Mixin(value = SoundEngine.class, remap = false)
public abstract class DeepEarHushMixin {
    @Unique private static final float TLDB_HUSH = 0.15F;

    // TASK-0037 / BUG-0028: play() and SoundInstance updates share this overload.
    // Hook only here so each fresh volume calculation gets the multiplier once.
    @Inject(method = "calculateVolume(FLnet/minecraft/sounds/SoundSource;)F", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
    private void tldb$hush(float volume, SoundSource source, CallbackInfoReturnable<Float> cir) {
        if (source == SoundSource.VOICE || source == SoundSource.MASTER) return;
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        ItemStack s = player.getMainHandItem();
        CustomData d = s.isEmpty() ? null : s.get(DataComponents.CUSTOM_DATA);
        if (d != null && "deep_ear".equals(d.copyTag().getString("tldb_unique"))) cir.setReturnValue(cir.getReturnValueF() * TLDB_HUSH);
    }
}
