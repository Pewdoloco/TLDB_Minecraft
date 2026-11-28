package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.EnchantCap;
import pewdoloco.tldb.BardBow;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Стол зачарований: не больше EnchantCap.MAX зачарований (и в подсказке, и в результате). */
@Mixin(value = EnchantmentMenu.class, remap = false)
public abstract class EnchantCapTableMixin {
    // Filter the candidate pool before rolling, so Infinity cannot consume a Bard Bow offer.
    @WrapOperation(method = "getEnchantmentList", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;"))
    private List<EnchantmentInstance> tldb$bardPool(RandomSource random, ItemStack stack, int level,
            Stream<Holder<Enchantment>> candidates, Operation<List<EnchantmentInstance>> original) {
        return original.call(random, stack, level, candidates.filter(e -> !BardBow.forbidsEnchantment(stack, e)));
    }

    @Inject(method = "getEnchantmentList", at = @At("RETURN"), cancellable = true, remap = false)
    private void tldb$cap(RegistryAccess access, ItemStack stack, int slot, int cost,
                          CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> list = new ArrayList<>(cir.getReturnValue());
        EnchantCap.trim(list);
        cir.setReturnValue(list);
    }
}
