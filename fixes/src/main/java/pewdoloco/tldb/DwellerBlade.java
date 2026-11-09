package pewdoloco.tldb;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

/**
 * «Клинок, что помнит тьму» (уникальная находка, custom_data tldb_unique:"dweller_blade"): светится, когда рядом Cave Dweller.
 * Вид — своя текстура через custom_model_data (ресурс-пак tldb_ru): 1 — воронёная сталь, 2 — лезвие горит голубым.
 * В 48 блоках — горит ровно, ближе 16 — мерцает. Раз в полсекунды для каждого игрока; клинок может лежать где угодно в инвентаре.
 * Заодно проставляет модель фиалу, найденному до появления текстур.
 */
public final class DwellerBlade {
    public static final String ID = "dweller_blade";
    private static final double FAR = 48, NEAR = 16;
    private static final CustomModelData IDLE = new CustomModelData(1), LIT = new CustomModelData(2);

    private DwellerBlade() {}

    /** Из ServerLevel.tick. */
    public static void tick(ServerLevel level) {
        long t = level.getGameTime();
        for (ServerPlayer p : level.players()) WorldTier.tick(p);
        if (t % 10 != 3) return;
        for (ServerPlayer p : level.players()) {
            MithrilSet.tick(p);
            LembasBag.debugFood(p);
            DeepRock.debug(p);
            Inventory inv = p.getInventory();
            ItemStack blade = null;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                String id = UniqueLoot.idOf(s);
                if (ID.equals(id)) blade = s;
                else if (GuardHorn.ID.equals(id)) GuardHorn.updateLook(p, s, t);
                else if (DeepEar.ID.equals(id)) DeepEar.updateLook(p, s, t);
                else if (LembasBag.ID.equals(id)) LembasBag.syncFood(s);
                else if (BardBow.ID.equals(id)) BardBow.updateLook(p, s);
                else if (Phial.ID.equals(id) && s.get(DataComponents.CUSTOM_MODEL_DATA) == null)
                    s.set(DataComponents.CUSTOM_MODEL_DATA, IDLE);
            }
            // Рог в открытом сундуке/бочке — показывает готовность того, кто смотрит.
            if (p.containerMenu != p.inventoryMenu)
                for (net.minecraft.world.inventory.Slot slot : p.containerMenu.slots) {
                    if (slot.container == inv || !GuardHorn.ID.equals(UniqueLoot.idOf(slot.getItem()))) continue;
                    GuardHorn.updateLook(p, slot.getItem(), t);
                    slot.setChanged();
                }
            if (blade == null) continue;
            if (Boolean.TRUE.equals(blade.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)))
                blade.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
            double d = Double.MAX_VALUE;
            for (CaveDwellerEntity e : level.getEntitiesOfClass(CaveDwellerEntity.class, p.getBoundingBox().inflate(FAR), CaveDwellerEntity::isAlive))
                d = Math.min(d, e.distanceTo(p));
            boolean glow = d <= FAR && (d > NEAR || (t / 10) % 2 == 0);
            CustomModelData want = glow ? LIT : IDLE;
            if (!want.equals(blade.get(DataComponents.CUSTOM_MODEL_DATA))) blade.set(DataComponents.CUSTOM_MODEL_DATA, want);
        }
    }
}
