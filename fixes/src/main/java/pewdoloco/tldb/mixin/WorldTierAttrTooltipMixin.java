package pewdoloco.tldb.mixin;

import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.neoforged.neoforge.common.util.AttributeUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.WorldTier;

import java.util.function.Consumer;

/** Цифры атрибутов в подсказке ослабленной в этом мире вещи — как у железного двойника (WorldTier.fixTooltip). */
@Mixin(value = AttributeUtil.class, remap = false)
public abstract class WorldTierAttrTooltipMixin {
    @Inject(method = "applyTextFor", at = @At("HEAD"), remap = false)
    private static void tldb$ironNumbers(ItemStack stack, Consumer<Component> out, Multimap<Holder<Attribute>, AttributeModifier> map,
                                         AttributeTooltipContext ctx, CallbackInfo ci) {
        try {
            WorldTier.fixTooltip(stack, map, ctx.player());
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
