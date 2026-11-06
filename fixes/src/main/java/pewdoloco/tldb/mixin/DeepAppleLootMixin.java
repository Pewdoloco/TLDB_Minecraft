package pewdoloco.tldb.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Зачарованное золотое яблоко — только находка в глубине (GDD: вернуть сердце можно только им, рецепта нет).
 * Любой лут (сундуки ванили и модов, мобы, блоки) проходит через CommonHooks.modifyLoot. Там:
 * в Верхнем мире на Y ≤ {@link #MAX_Y} яблоко остаётся, но не больше одного за раз;
 * выше, а также в Незере и Энде — вместо него обычное золотое яблоко (столько же штук).
 */
@Mixin(value = CommonHooks.class, remap = false)
public abstract class DeepAppleLootMixin {
    @Unique private static final int MAX_Y = -32;

    @Inject(method = "modifyLoot(Lnet/minecraft/resources/ResourceLocation;Lit/unimi/dsi/fastutil/objects/ObjectArrayList;Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
            at = @At("RETURN"), remap = false)
    private static void tldb$deepApple(ResourceLocation id, ObjectArrayList<ItemStack> loot, LootContext ctx,
                                       CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir) {
        ObjectArrayList<ItemStack> out = cir.getReturnValue();
        if (out == null || out.isEmpty()) return;
        pewdoloco.tldb.UniqueLoot.filter(out, ctx.getLevel().getServer(), ctx.getParamOrNull(LootContextParams.THIS_ENTITY));
        Vec3 at = ctx.getParamOrNull(LootContextParams.ORIGIN);
        boolean deep = at != null && ctx.getLevel().dimension() == Level.OVERWORLD && at.y <= MAX_Y;
        boolean kept = false;
        for (int i = 0; i < out.size(); i++) {
            ItemStack s = out.get(i);
            if (!s.is(Items.ENCHANTED_GOLDEN_APPLE)) continue;
            if (deep && !kept) {
                kept = true;
                if (s.getCount() > 1) out.set(i, s.copyWithCount(1));
            } else if (deep) {
                out.set(i, ItemStack.EMPTY);
            } else {
                out.set(i, new ItemStack(Items.GOLDEN_APPLE, s.getCount()));
            }
        }
        out.removeIf(ItemStack::isEmpty);
    }
}
