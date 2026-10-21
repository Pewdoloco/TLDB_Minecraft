package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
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
        if (!open) return false;
        BlockState state = player.serverLevel().getBlockState(pos);
        if (state.is(TLDB_FORTIFIED)) return false;
        return !(state.getBlock() instanceof DoorBlock door) || door.type().canOpenByHand();
    }
}
