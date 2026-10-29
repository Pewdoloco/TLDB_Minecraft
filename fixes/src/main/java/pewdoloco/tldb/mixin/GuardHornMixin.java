package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.GuardHorn;

/** «Рог стража»: после того как рог прозвучал — страх вокруг и зов на 100 блоков. */
@Mixin(value = InstrumentItem.class, remap = false)
public abstract class GuardHornMixin {
    @Inject(method = "use", at = @At("RETURN"), remap = false)
    private void tldb$guardHorn(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!(level instanceof ServerLevel sl) || !cir.getReturnValue().getResult().consumesAction()) return;
        ItemStack s = player.getItemInHand(hand);
        if (GuardHorn.is(s)) GuardHorn.blown(sl, player, s);
    }
}
