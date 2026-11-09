package pewdoloco.tldb.mixin;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Improved Mobs вешает на броню мобов случайную отделку из всего реестра — в том числе нашу tldb:ithil
 * («лунное серебро»). Её узор с чужим материалом (и наоборот) не имеет текстуры — броня чёрно-фиолетовая.
 * Если выпало что-то из tldb — броня остаётся без отделки.
 */
@Pseudo
@Mixin(targets = "io.github.flemmli97.improvedmobs.common.utils.Utils", remap = false)
public abstract class ImprovedMobsTrimMixin {
    @Redirect(method = "equipArmor", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/item/ItemStack;set(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object tldb$noOurTrim(ItemStack stack, DataComponentType<?> type, Object value) {
        if (value instanceof ArmorTrim t && (ours(t.pattern().unwrapKey()) || ours(t.material().unwrapKey()))) return null;
        @SuppressWarnings("unchecked") DataComponentType<Object> ty = (DataComponentType<Object>) type;
        return stack.set(ty, value);
    }

    private static boolean ours(java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> k) {
        return k.isPresent() && "tldb".equals(k.get().location().getNamespace());
    }
}
