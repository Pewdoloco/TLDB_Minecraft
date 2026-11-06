package pewdoloco.tldb.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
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
 * «Ухо глубин» в основной руке — вслушиваешься: все звуки, кроме ударов кирки от Уха (сервер шлёт их в канал «Голос»),
 * тише в {@value #TLDB_HUSH} раза. Во второй руке Ухо работает как обычно, без приглушения.
 * Действует на звуки, которые начинаются, и на длящиеся (дождь, эмбиент) при их обновлении.
 */
@Mixin(value = SoundEngine.class, remap = false)
public abstract class DeepEarHushMixin {
    @Unique private static final float TLDB_HUSH = 0.15F;

    @Inject(method = "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F", at = @At("RETURN"), cancellable = true, remap = false)
    private void tldb$hush(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
        if (sound.getSource() == SoundSource.VOICE || sound.getSource() == SoundSource.MASTER) return;
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        ItemStack s = player.getMainHandItem();
        CustomData d = s.isEmpty() ? null : s.get(DataComponents.CUSTOM_DATA);
        if (d != null && "deep_ear".equals(d.copyTag().getString("tldb_unique"))) cir.setReturnValue(cir.getReturnValueF() * TLDB_HUSH);
    }
}
