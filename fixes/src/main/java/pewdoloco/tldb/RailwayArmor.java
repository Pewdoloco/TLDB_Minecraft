package pewdoloco.tldb;

import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class RailwayArmor {
    private static final String ARMOR = "TldbRailwayArmor";
    private static final String ARMOR_MATERIAL = "TldbRailwayArmorMaterial";
    private static final String MODULE = "#railway_armor";
    private static final int CREATIVE_ARMOR = 1;
    private static final int PAID_ARMOR = 2;

    private RailwayArmor() {}

    public static boolean installed(MinecartFurnace engine) {
        return engine.getPersistentData().getInt(ARMOR) != 0;
    }

    public static boolean handles(ItemStack used) {
        return used.is(Items.IRON_BLOCK) || used.is(Items.SHEARS);
    }

    public static void interact(MinecartFurnace engine, ServerPlayer player, ItemStack used) {
        var locomotive = (RailwayLocomotive) engine;
        boolean fitting = used.is(Items.IRON_BLOCK);
        String result;
        if (!GameplayModules.enabled(player.serverLevel(), "#railway")
                || (fitting && !GameplayModules.enabled(player.serverLevel(), MODULE))) {
            result = "Установка брони отключена на сервере";
        } else if (!locomotive.railwayParked() || engine.getDeltaMovement().horizontalDistanceSqr() > 0.0001) {
            result = "Для работы с бронёй поставь локомотив на ручной тормоз";
        } else if (!fitting && installed(engine)) {
            ItemStack refund = takeArmor(engine);
            if (refund.isEmpty()) {
                result = "Броня снята · в творческом режиме блок при установке не тратился";
            } else {
                var inventory = player.getInventory();
                // Creative Inventory.add can consume overflow instead of leaving it for the drop.
                boolean hasSpace = inventory.getFreeSlot() >= 0 || inventory.getSlotWithRemainingSpace(refund) >= 0;
                if (hasSpace && player.addItem(refund)) {
                    result = "Броня снята · блок железа возвращён";
                } else {
                    player.drop(refund, false);
                    result = "Броня снята · блок железа лежит рядом";
                }
            }
        } else if (!fitting) {
            result = "На локомотиве нет брони";
        } else if (installed(engine)) {
            result = "Броня уже установлена";
        } else {
            var data = engine.getPersistentData();
            boolean creative = player.getAbilities().instabuild;
            data.putInt(ARMOR, creative ? CREATIVE_ARMOR : PAID_ARMOR);
            if (!creative) data.put(ARMOR_MATERIAL, used.copyWithCount(1).save(engine.registryAccess()));
            used.consume(1, player);
            locomotive.railwaySetArmorVisible(true);
            result = creative ? "Броня установлена · блок железа не потрачен" : "Броня установлена";
        }
        RailwayNotices.coupling(player, Component.literal(result));
        if (GameplayModules.enabled(player.serverLevel(), "#railway")) locomotive.railwayShowStatus(player);
        if (engine.getTags().contains("tldb.test11.engine")) {
            Dev.log(player.serverLevel().getServer(), "[tldb railway] {}: {} ({})", engine.getStringUUID(), result,
                    engine.blockPosition().toShortString());
        }
    }

    public static ItemStack takeArmor(MinecartFurnace engine) {
        var data = engine.getPersistentData();
        ItemStack refund = ItemStack.EMPTY;
        if (data.getInt(ARMOR) == PAID_ARMOR) {
            // Armor saved in 1.42.7 had no material tag.
            refund = Items.IRON_BLOCK.getDefaultInstance();
            if (data.contains(ARMOR_MATERIAL, Tag.TAG_COMPOUND)) {
                refund = ItemStack.parse(engine.registryAccess(), data.getCompound(ARMOR_MATERIAL))
                        .filter(item -> item.is(Items.IRON_BLOCK)).orElse(refund);
            }
            refund.setCount(1);
        }
        data.remove(ARMOR);
        data.remove(ARMOR_MATERIAL);
        ((RailwayLocomotive) engine).railwaySetArmorVisible(false);
        return refund;
    }

    static boolean active(MinecartFurnace engine, ServerLevel level) {
        return installed(engine) && GameplayModules.enabled(level, "#railway") && GameplayModules.enabled(level, MODULE)
                && ((RailwayLocomotive) engine).railwayThrust().horizontalDistanceSqr() > 1.0e-7
                && RailwayCouplings.onTrack(level, engine.getCurrentRailPosition())
                && !RailwayCouplings.holding(engine, level);
    }

}
