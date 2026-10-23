package pewdoloco.tldb.mixin;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.PlacedBlocks;

/** Запоминаем блоки, поставленные игроками (см. PlacedBlocks). */
@Mixin(value = BlockItem.class, remap = false)
public abstract class BlockItemPlaceMixin {
    @Inject(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN"), remap = false)
    private void tldb$rememberPlaced(BlockPlaceContext ctx, CallbackInfoReturnable<InteractionResult> cir) {
        if (ctx.getPlayer() != null && !ctx.getLevel().isClientSide && cir.getReturnValue().consumesAction()) {
            PlacedBlocks.record(ctx.getLevel(), ctx.getClickedPos());
        }
    }
}
