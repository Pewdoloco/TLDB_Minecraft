package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.DeepRock;

/** Игрок разбил блок: кирка мастера глубин звенит по крепкой породе. */
@Mixin(value = ServerPlayerGameMode.class, remap = false)
public abstract class DeepRockBreakMixin {
    @Shadow @Final protected ServerPlayer player;

    @Inject(method = "destroyBlock", at = @At("HEAD"), remap = false)
    private void tldb$ring(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        DeepRock.onBreak(player, pos, player.level().getBlockState(pos));
    }
}
