package pewdoloco.tldb.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpyglassItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.DeepEar;

/** «Ухо глубин» — не подзорная труба: ПКМ не приближает (работает само, пока в руке). */
@Mixin(value = SpyglassItem.class, remap = false)
public abstract class DeepEarNoZoomMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$noZoom(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack s = player.getItemInHand(hand);
        if (DeepEar.is(s)) cir.setReturnValue(InteractionResultHolder.pass(s));
    }
}
