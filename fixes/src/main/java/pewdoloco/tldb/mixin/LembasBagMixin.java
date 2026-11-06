package pewdoloco.tldb.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.LembasBag;

/** «Свёрток лембаса»: еда, положенная на свёрток, — в запас; ПКМ свёртком — поесть. */
@Mixin(value = Item.class, remap = false)
public abstract class LembasBagMixin {
    @Inject(method = "overrideOtherStackedOnMe", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$pack(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess carried,
                           CallbackInfoReturnable<Boolean> cir) {
        if (LembasBag.is(stack) && !other.isEmpty() && slot.allowModification(player) && LembasBag.pack(stack, other, player, carried))
            cir.setReturnValue(true);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$eat(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack s = player.getItemInHand(hand);
        if (!LembasBag.is(s)) return;
        cir.setReturnValue(LembasBag.eat(level, player, s) ? InteractionResultHolder.sidedSuccess(s, level.isClientSide) : InteractionResultHolder.fail(s));
    }
}
