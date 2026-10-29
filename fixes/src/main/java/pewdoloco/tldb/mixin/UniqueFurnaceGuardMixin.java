package pewdoloco.tldb.mixin;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.UniqueLoot;

/** Уникальные находки не переплавляются (железные вещи иначе ушли бы в самородки). */
@Mixin(value = AbstractFurnaceBlockEntity.class, remap = false)
public abstract class UniqueFurnaceGuardMixin {
    @Inject(method = "canBurn", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$noUniqueSmelt(RegistryAccess access, RecipeHolder<?> recipe, NonNullList<ItemStack> items,
                                           int maxStack, AbstractFurnaceBlockEntity furnace,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (UniqueLoot.idOf(items.get(0)) != null) cir.setReturnValue(false);
    }
}
