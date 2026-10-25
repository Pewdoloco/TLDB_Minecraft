package pewdoloco.tldb.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Подпись в карточке предмета у блоков из тега tldb:fortified — их не ломают шахтёры и Cave Dweller. */
@Mixin(value = ItemStack.class, remap = false)
public abstract class FortifiedTooltipMixin {
    @Unique private static final TagKey<Block> TLDB_FORTIFIED = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("tldb", "fortified"));

    @Inject(method = "getTooltipLines", at = @At("RETURN"), remap = false)
    private void tldb$fortified(Item.TooltipContext ctx, Player player, TooltipFlag flag, CallbackInfoReturnable<List<Component>> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof BlockItem bi && bi.getBlock().defaultBlockState().is(TLDB_FORTIFIED)) {
            List<Component> lines = cir.getReturnValue();
            if (lines.isEmpty() || !lines.contains(Component.translatable("tooltip.tldb.fortified"))) {
                lines.add(Math.min(1, lines.size()), Component.translatable("tooltip.tldb.fortified").withStyle(ChatFormatting.DARK_AQUA));
            }
        }
    }
}
