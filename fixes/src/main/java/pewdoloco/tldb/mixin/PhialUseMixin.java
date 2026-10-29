package pewdoloco.tldb.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.Phial;

/** ПКМ «Фиалом звёздного света» (сердце моря с custom_data tldb_unique:"phial") — изгнать Cave Dweller. */
@Mixin(value = Item.class, remap = false)
public abstract class PhialUseMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$phial(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack s = player.getItemInHand(hand);
        if (!Phial.is(s)) return;
        boolean done = Phial.use(level, player, s);
        cir.setReturnValue(done ? InteractionResultHolder.sidedSuccess(s, level.isClientSide) : InteractionResultHolder.fail(s));
    }
}
