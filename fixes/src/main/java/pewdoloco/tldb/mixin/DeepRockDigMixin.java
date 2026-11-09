package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.DeepRock;

/** Скорость копания игрока (NeoForge Player.getDigSpeed; клиент и сервер считают одинаково): порода крепче с глубиной; незерит/алмаз не в своём мире — как железо. */
@Mixin(value = Player.class, remap = false)
public abstract class DeepRockDigMixin {
    @Inject(method = "getDigSpeed", at = @At("RETURN"), cancellable = true, remap = false)
    private void tldb$deepRock(BlockState state, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        float v = cir.getReturnValueF();
        Player self = (Player) (Object) this;
        float w = pewdoloco.tldb.WorldTier.dig(self, state, DeepRock.apply(self, state, pos, v));
        if (w != v) cir.setReturnValue(w);
    }
}
