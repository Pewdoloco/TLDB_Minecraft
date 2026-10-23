package pewdoloco.tldb.mixin;

import com.example.soundattract.network.SoundMessage;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Звуки блоков (ломание, удар кирки, установка) засчитываются, только если игрок, приславший звук, сам рядом (6 блоков):
 * это шумит он сам. Иначе копающие мобы слышат друг друга и сбегаются копать в ту же точку — «разбирают» всё вокруг.
 */
@Mixin(value = SoundMessage.class, remap = false)
public abstract class SoundAttractNoiseFilterMixin {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$onlyOwnBlockNoise(SoundMessage msg, IPayloadContext ctx, CallbackInfo ci) {
        String path = msg.getSoundId() == null ? "" : msg.getSoundId().getPath();
        if (!path.startsWith("block.") || !(path.endsWith(".break") || path.endsWith(".hit") || path.endsWith(".place"))) return;
        Player p = ctx.player();
        if (p != null && msg.getPosition() != null && p.position().distanceToSqr(msg.getPosition()) > 6 * 6) ci.cancel();
    }
}
