package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.UniqueLoot;

/** Уникальные находки не идут в крафт (верстак и сетка инвентаря): результата нет. */
@Mixin(value = CraftingMenu.class, remap = false)
public abstract class UniqueCraftGuardMixin {
    @Inject(method = "slotChangedCraftingGrid", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$noUniqueCraft(AbstractContainerMenu menu, Level level, Player player, CraftingContainer grid,
                                           ResultContainer result, RecipeHolder<CraftingRecipe> recipe, CallbackInfo ci) {
        if (level.isClientSide) return;
        for (ItemStack s : grid.getItems()) {
            if (UniqueLoot.idOf(s) == null && !pewdoloco.tldb.MountainHeart.is(s)) continue;
            result.setItem(0, ItemStack.EMPTY);
            menu.setRemoteSlot(0, ItemStack.EMPTY);
            if (player instanceof net.minecraft.server.level.ServerPlayer sp)
                sp.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(
                        menu.containerId, menu.incrementStateId(), 0, ItemStack.EMPTY));
            ci.cancel();
            return;
        }
    }
}
