package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.MountainHeart;

/** «Сердце горы»: второе в инвентарь не поднять — глухой каменный звук. */
@Mixin(value = ItemEntity.class, remap = false)
public abstract class MountainHeartPickupMixin {
    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$oneHeart(Player player, CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (self.level().isClientSide || !MountainHeart.is(self.getItem()) || self.hasPickUpDelay()) return;
        if (!MountainHeart.has(player)) return;
        ci.cancel();
        MountainHeart.refuse((ServerLevel) self.level(), player);
    }
}
