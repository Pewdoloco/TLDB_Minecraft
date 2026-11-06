package pewdoloco.tldb;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

/**
 * У шахтёра всегда кирка в левой руке. Enhanced AI даёт каменную, только если рука пуста, а Improved Mobs часто успевает
 * положить туда щит — такой шахтёр не мог копать камень (замер 6 ноя: с киркой меньше половины).
 * Что было в руке — исчезает (снаряжение модов и так не выпадает); кирка тоже не выпадает.
 */
public final class MinerTool {
    private MinerTool() {}

    public static void ensurePickaxe(Mob m) {
        if (m.level().isClientSide || m instanceof CaveDwellerEntity || !(m instanceof MinerFlag f) || !f.tldb$isMiner()) return;
        if (m.getOffhandItem().is(ItemTags.PICKAXES)) return;
        m.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.STONE_PICKAXE));
        m.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
    }
}
