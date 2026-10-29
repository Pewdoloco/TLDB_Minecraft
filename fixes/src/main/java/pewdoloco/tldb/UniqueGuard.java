package pewdoloco.tldb;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Уникальные находки не расходуются: не идут в крафт и в печь (иначе вещь пропала бы навсегда и не вернулась в лут).
 * С флагом tldb_no_enchant (клинок) — ещё и не зачаровываются (стол, наковальня): их свойство — своё.
 */
public final class UniqueGuard {
    private UniqueGuard() {}

    public static boolean noEnchant(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d != null && d.copyTag().getBoolean("tldb_no_enchant");
    }
}
