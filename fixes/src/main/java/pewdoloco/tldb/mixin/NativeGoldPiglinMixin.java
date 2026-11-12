package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.WorldTier;

/** «Своё не трогают»: золотая руда и позолоченный чернокамень, разбитые золотой киркой, не злят пиглинов
 *  (WorldTier.ownGold). Сундуки, бочки и золотые блоки — как в ванили. */
@Mixin(value = Block.class, remap = false)
public abstract class NativeGoldPiglinMixin {
    @WrapWithCondition(method = "playerWillDestroy", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/monster/piglin/PiglinAi;angerNearbyPiglins(Lnet/minecraft/world/entity/player/Player;Z)V"),
            remap = false)
    private boolean tldb$ownGold(Player player, boolean onlyIfSeen, @Local(argsOnly = true) BlockState state) {
        return !WorldTier.ownGold(player, state);
    }
}
