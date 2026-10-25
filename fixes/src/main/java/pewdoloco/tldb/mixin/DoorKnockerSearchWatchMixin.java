package pewdoloco.tldb.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Наблюдение Door Knocker: поиск двери закончился ничем — сообщить (иначе попытка проходит молча). */
@Mixin(targets = "com.apelsinpro2009.doorknocker.DoorKnockerManager$DoorSearch", remap = false)
public abstract class DoorKnockerSearchWatchMixin {
    @Shadow(remap = false) @Final ServerPlayer player;
    @Shadow(remap = false) @Final boolean trapdoors;
    @Shadow(remap = false) @Final int max;
    @Shadow(remap = false) BlockPos selected;

    @Inject(method = "complete", at = @At("HEAD"), remap = false)
    private void tldb$reportNothing(CallbackInfo ci) {
        if (selected == null && player.getTags().contains("tldb.dk_watch"))
            player.sendSystemMessage(Component.literal("[стук] " + (trapdoors ? "люка" : "двери") + " в радиусе " + max
                    + " бл. не нашлось — попытка пропала").withStyle(ChatFormatting.GRAY));
    }
}
