package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The same head-cell water check and synced item tag as tldb:dynlight/level. */
public final class UnderwaterHandLight {
    public static final TagKey<Item> ALLOWED = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("tldb", "underwater_hand_lights"));
    private UnderwaterHandLight() {}

    public static boolean submerged(LivingEntity entity) {
        return entity.level().getFluidState(BlockPos.containing(entity.getEyePosition())).is(FluidTags.WATER);
    }

    public static boolean allowed(ItemStack stack) { return stack.is(ALLOWED); }
}
