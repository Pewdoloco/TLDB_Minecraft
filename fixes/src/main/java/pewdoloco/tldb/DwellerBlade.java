package pewdoloco.tldb;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

/**
 * «Клинок, что помнит тьму» (уникальная находка, custom_data tldb_unique:"dweller_blade"): мерцает, когда рядом Cave Dweller.
 * В 48 блоках — ровное сияние (зачарованный блеск), ближе 16 — сияние пульсирует. Без Dweller — обычный меч.
 * Раз в полсекунды для каждого игрока; клинок может лежать где угодно в инвентаре.
 */
public final class DwellerBlade {
    public static final String ID = "dweller_blade";
    private static final double FAR = 48, NEAR = 16;

    private DwellerBlade() {}

    /** Из ServerLevel.tick. */
    public static void tick(ServerLevel level) {
        long t = level.getGameTime();
        if (t % 10 != 3) return;
        for (ServerPlayer p : level.players()) {
            Inventory inv = p.getInventory();
            ItemStack blade = null;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (ID.equals(UniqueLoot.idOf(s))) { blade = s; break; }
            }
            if (blade == null) continue;
            double d = Double.MAX_VALUE;
            for (CaveDwellerEntity e : level.getEntitiesOfClass(CaveDwellerEntity.class, p.getBoundingBox().inflate(FAR), CaveDwellerEntity::isAlive))
                d = Math.min(d, e.distanceTo(p));
            boolean glow = d <= FAR && (d > NEAR || (t / 10) % 2 == 0);
            Boolean cur = blade.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
            if (glow && !Boolean.TRUE.equals(cur)) blade.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
            else if (!glow && Boolean.TRUE.equals(cur)) blade.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
        }
    }
}
