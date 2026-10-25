package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Door Knocker: укреплённые (тег tldb:fortified) и не открываемые рукой двери «призрак» не открывает — только стучит. */
@Mixin(targets = "com.apelsinpro2009.doorknocker.DoorKnockerManager", remap = false)
public abstract class DoorKnockerManagerMixin {
    @Unique
    private static final TagKey<Block> TLDB_FORTIFIED = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("tldb", "fortified"));

    @ModifyExpressionValue(method = "trigger", remap = false,
            at = @At(value = "INVOKE", target = "Lcom/apelsinpro2009/doorknocker/TargetSettings;canOpen(ZZD)Z", remap = false))
    private static boolean tldb$knockOnlyOnFortified(boolean open, @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) BlockPos pos) {
        BlockState state = player.serverLevel().getBlockState(pos);
        String why;
        boolean result;
        if (!open) { result = false; why = "только стук (шанс открыть не выпал)"; }
        else if (state.is(TLDB_FORTIFIED)) { result = false; why = "только стук (укреплённая — не открывается)"; }
        else if (state.getBlock() instanceof DoorBlock door && !door.type().canOpenByHand()) { result = false; why = "только стук (рукой не открывается)"; }
        else { result = true; why = "ОТКРОЕТСЯ сама"; }
        if (player.getTags().contains("tldb.dk_watch")) {
            player.sendSystemMessage(Component.literal("[стук] ").withStyle(ChatFormatting.GOLD)
                    .append(state.getBlock().getName().withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" в " + String.format("%.0f", Math.sqrt(pos.distSqr(player.blockPosition()))) + " бл. ("
                            + pos.toShortString() + "): " + why).withStyle(result ? ChatFormatting.RED : ChatFormatting.GRAY)));
        }
        pewdoloco.tldb.FootstepsAway.schedule(player.serverLevel(), pos, player); // кто-то убегает от двери
        return result;
    }
}
