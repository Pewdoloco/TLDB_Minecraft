package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.UniqueLoot;

import java.util.function.Consumer;

/** Уникальная находка сломалась от износа — утеряна, снова может выпасть. */
@Mixin(value = ItemStack.class, remap = false)
public abstract class UniqueLossBreakMixin {
    @Unique private String tldb$uid;

    @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), remap = false)
    private void tldb$before(int amount, ServerLevel level, ServerPlayer player, Consumer<Item> onBreak, CallbackInfo ci) {
        tldb$uid = UniqueLoot.keyOf((ItemStack) (Object) this);
    }

    @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
            at = @At("TAIL"), remap = false)
    private void tldb$after(int amount, ServerLevel level, ServerPlayer player, Consumer<Item> onBreak, CallbackInfo ci) {
        if (tldb$uid != null && ((ItemStack) (Object) this).isEmpty()) UniqueLoot.release(tldb$uid, level.getServer());
        tldb$uid = null;
    }
}
