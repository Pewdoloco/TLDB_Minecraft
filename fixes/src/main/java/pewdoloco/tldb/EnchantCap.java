package pewdoloco.tldb;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Iterator;
import java.util.List;

/**
 * Не больше {@value #MAX} зачарований на одном предмете (проклятия не в счёт).
 * Стол зачарований отбрасывает лишние (EnchantCapTableMixin). Наковальня не даёт результата, если в нём стало бы
 * больше {@value #MAX} и больше, чем было на левом предмете (найденная вещь с 4 — чинить и переименовать можно);
 * вместо «Слишком дорого!» пишет «Больше рун не уместить» (EnchantCapAnvilMixin, EnchantCapAnvilScreenMixin).
 * Подробности — в «Своде рун» (находка, gen_uniques.py).
 */
public final class EnchantCap {
    public static final int MAX = 3;
    /** Стоимость-метка в наковальне: результат убран из-за предела (экран показывает свой текст). */
    public static final int SENTINEL = 777;
    /** Separate anvil feedback; do not confuse a forbidden rune with the three-rune limit. */
    public static final int BARD_INFINITY_SENTINEL = 778;

    private EnchantCap() {}

    public static int count(ItemEnchantments e) {
        if (e == null) return 0;
        int n = 0;
        for (Holder<Enchantment> h : e.keySet()) if (!h.is(EnchantmentTags.CURSE)) n++;
        return n;
    }

    public static int count(ItemStack s) {
        return count(s.get(DataComponents.ENCHANTMENTS)) + count(s.get(DataComponents.STORED_ENCHANTMENTS));
    }

    /** Список со стола: оставить первые {@value #MAX} не-проклятий (проклятия остаются). */
    public static void trim(List<EnchantmentInstance> list) {
        int n = 0;
        for (Iterator<EnchantmentInstance> it = list.iterator(); it.hasNext(); ) {
            EnchantmentInstance e = it.next();
            if (e.enchantment.is(EnchantmentTags.CURSE)) continue;
            if (++n > MAX) it.remove();
        }
    }
}
