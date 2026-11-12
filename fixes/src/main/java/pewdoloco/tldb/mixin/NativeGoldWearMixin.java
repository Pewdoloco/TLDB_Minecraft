package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.WorldTier;

/** «Родной металл»: золотые инструменты в Незере изнашиваются медленнее (WorldTier.goldWear). Сюда приходит
 *  износ из ItemStack.hurtAndBreak после «Прочности»; уровень — тот, где вещь используют. */
@Mixin(value = EnchantmentHelper.class, remap = false)
public abstract class NativeGoldWearMixin {
    @Inject(method = "processDurabilityChange", at = @At("RETURN"), cancellable = true, remap = false)
    private static void tldb$nativeGold(ServerLevel level, ItemStack stack, int amount, CallbackInfoReturnable<Integer> cir) {
        int v = cir.getReturnValue();
        if (v <= 0) return;
        int w = WorldTier.goldWear(level, stack, v);
        if (w != v) cir.setReturnValue(w);
    }
}
