package pewdoloco.tldb.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.WorldTier;

import java.util.List;

/** Подсказка вещи, ослабленной в мире игрока (WorldTier): серая строка под названием. */
@Mixin(value = ItemStack.class, remap = false)
public abstract class WorldTierTooltipMixin {
    @Inject(method = "getTooltipLines", at = @At("RETURN"), remap = false)
    private void tldb$worldTier(Item.TooltipContext ctx, Player player, TooltipFlag flag, CallbackInfoReturnable<List<Component>> cir) {
        Component line = WorldTier.tooltip((ItemStack) (Object) this, player);
        if (line == null) return;
        List<Component> list = cir.getReturnValue();
        try {
            list.add(Math.min(1, list.size()), line);
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
