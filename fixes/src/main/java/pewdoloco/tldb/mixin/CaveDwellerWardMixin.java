package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * «Оберег» от Cave Dweller: горящий фонарь (блоки #tldb:ward_lights в 8 блоках) или фонарь в руке игрока рядом
 * (#tldb:ward_items, 12 блоков). Раз в секунду ставит/снимает тег tldb.warded; что он делает — решает датапак (tldb:dweller).
 */
@Mixin(targets = "pt.gif.cave_dweller.entity.CaveDwellerEntity", remap = false)
public abstract class CaveDwellerWardMixin {
    @Unique private static final TagKey<Block> TLDB_WARD_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("tldb", "ward_lights"));
    @Unique private static final TagKey<Item> TLDB_WARD_ITEMS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("tldb", "ward_items"));

    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private void tldb$ward(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        Level level = self.level();
        if (level.isClientSide || self.tickCount % 20 != 0) return;
        if (tldb$warded(self, level)) self.addTag("tldb.warded");
        else self.removeTag("tldb.warded");
    }

    @Unique
    private static boolean tldb$warded(Entity self, Level level) {
        for (Player p : level.players()) {
            if (p.distanceToSqr(self) <= 12 * 12 && (p.getItemInHand(InteractionHand.MAIN_HAND).is(TLDB_WARD_ITEMS)
                    || p.getItemInHand(InteractionHand.OFF_HAND).is(TLDB_WARD_ITEMS))) return true;
        }
        BlockPos c = self.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(c.offset(-8, -4, -8), c.offset(8, 4, 8))) {
            if (level.getBlockState(pos).is(TLDB_WARD_BLOCKS)) return true;
        }
        return false;
    }
}
