package pewdoloco.tldb;

import com.mojang.authlib.GameProfile;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.List;
import java.util.UUID;

/** Exercises actual enchanting menus and ammunition rules without placing blocks or issuing unique loot. */
public final class BardBowChecks {
    private BardBowChecks() {}

    private static void check(CommandSourceStack source, boolean condition, String message) {
        if (!condition) throw new IllegalStateException("BARD FAIL: " + message);
        if (source.isSilent()) Dev.log(source.getServer(), "[TLDB CHECK] PASS {}", message);
        source.sendSuccess(() -> Component.literal("[TLDB CHECK] PASS " + message), false);
    }

    private static ItemStack bow() {
        ItemStack stack = new ItemStack(Items.BOW);
        CompoundTag tag = new CompoundTag();
        tag.putString("tldb_unique", BardBow.ID);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    private static AnvilMenu anvil(FakePlayer player, ItemStack left, ItemStack right) {
        AnvilMenu menu = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.NULL);
        menu.getSlot(0).set(left);
        menu.getSlot(1).set(right);
        menu.createResult();
        return menu;
    }

    public static int verify(CommandSourceStack source) {
        if (!Dev.on(source.getServer())) {
            source.sendFailure(Component.literal("Для тестов включи датапак tldb_testkit."));
            return 0;
        }
        ServerLevel level = source.getServer().overworld();
        var lookup = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var infinity = lookup.getOrThrow(Enchantments.INFINITY);
        var power = lookup.getOrThrow(Enchantments.POWER);
        var flame = lookup.getOrThrow(Enchantments.FLAME);
        var punch = lookup.getOrThrow(Enchantments.PUNCH);
        var unbreaking = lookup.getOrThrow(Enchantments.UNBREAKING);
        FakePlayer player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "TLDBBardCheck"));
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        var stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        stored.set(infinity, 1);
        book.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());

        for (boolean creative : new boolean[] {false, true}) {
            player.getAbilities().instabuild = creative;
            AnvilMenu blocked = anvil(player, bow(), book.copy());
            check(source, blocked.getSlot(2).getItem().isEmpty()
                    && blocked.getCost() == EnchantCap.BARD_INFINITY_SENTINEL,
                    "Bard Infinity anvil rejected creative=" + creative);
            check(source, blocked.getSlot(0).getItem().getCount() == 1 && blocked.getSlot(1).getItem().getCount() == 1,
                    "rejection preserves inputs creative=" + creative);
            AnvilMenu normal = anvil(player, new ItemStack(Items.BOW), book.copy());
            check(source, normal.getSlot(2).getItem().getEnchantmentLevel(infinity) == 1,
                    "ordinary bow Infinity retained creative=" + creative);
        }
        player.getAbilities().instabuild = false;
        ItemStack powerBook = new ItemStack(Items.ENCHANTED_BOOK);
        var powerStored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        powerStored.set(power, 3);
        powerBook.set(DataComponents.STORED_ENCHANTMENTS, powerStored.toImmutable());
        check(source, anvil(player, bow(), powerBook).getSlot(2).getItem().getEnchantmentLevel(power) == 3,
                "Bard other enchantments accepted");

        ItemStack legacy = bow();
        legacy.enchant(infinity, 1);
        legacy.enchant(power, 3);
        legacy.setDamageValue(100);
        check(source, legacy.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).getLevel(infinity) == 1
                && legacy.getEnchantmentLevel(infinity) == 0 && legacy.getEnchantmentLevel(power) == 3,
                "legacy Infinity inactive without deleting stored enchantments");
        ItemStack arrows = new ItemStack(Items.ARROW, 16);
        check(source, EnchantmentHelper.processAmmoUse(level, legacy, arrows, 1) == 1,
                "legacy Bard consumes ordinary arrows");
        ItemStack regular = new ItemStack(Items.BOW);
        regular.enchant(infinity, 1);
        check(source, EnchantmentHelper.processAmmoUse(level, regular, arrows, 1) == 0,
                "ordinary bow still saves arrows");
        AnvilMenu rename = anvil(player, legacy.copy(), ItemStack.EMPTY);
        rename.setItemName("Bard legacy check");
        check(source, !rename.getSlot(2).getItem().isEmpty()
                && rename.getSlot(2).getItem().getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).getLevel(infinity) == 1,
                "legacy bow rename preserves data");
        ItemStack repaired = anvil(player, legacy.copy(), new ItemStack(Items.BOW)).getSlot(2).getItem();
        check(source, !repaired.isEmpty() && repaired.getDamageValue() < 100
                && repaired.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).getLevel(infinity) == 1,
                "legacy bow repair preserves data");
        ItemStack capped = bow();
        capped.enchant(power, 3);
        capped.enchant(flame, 1);
        capped.enchant(punch, 1);
        ItemStack fourthBook = new ItemStack(Items.ENCHANTED_BOOK);
        var fourth = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        fourth.set(unbreaking, 3);
        fourthBook.set(DataComponents.STORED_ENCHANTMENTS, fourth.toImmutable());
        AnvilMenu limit = anvil(player, capped, fourthBook);
        check(source, limit.getSlot(2).getItem().isEmpty() && limit.getCost() == EnchantCap.SENTINEL,
                "three-enchantment cap unchanged");

        try {
            var method = EnchantmentMenu.class.getDeclaredMethod("getEnchantmentList", RegistryAccess.class, ItemStack.class, int.class, int.class);
            method.setAccessible(true);
            var seedField = EnchantmentMenu.class.getDeclaredField("enchantmentSeed");
            seedField.setAccessible(true);
            EnchantmentMenu table = new EnchantmentMenu(0, player.getInventory(), ContainerLevelAccess.NULL);
            int ordinaryInfinity = 0, bardEnchantments = 0;
            for (int seed = 0; seed < 128; seed++) {
                ((DataSlot) seedField.get(table)).set(seed);
                for (ItemStack stack : List.of(bow(), new ItemStack(Items.BOW))) {
                    @SuppressWarnings("unchecked")
                    var offers = (List<EnchantmentInstance>) method.invoke(table, level.registryAccess(), stack, 2, 30);
                    if (BardBow.isBow(stack)) {
                        if (offers.stream().anyMatch(e -> e.enchantment.is(Enchantments.INFINITY)))
                            throw new IllegalStateException("Infinity offered for Bard Bow seed=" + seed);
                        bardEnchantments += offers.size();
                    } else if (offers.stream().anyMatch(e -> e.enchantment.is(Enchantments.INFINITY))) ordinaryInfinity++;
                }
            }
            check(source, bardEnchantments > 0 && ordinaryInfinity > 0,
                    "128 actual table seeds: Bard filtered; ordinary Infinity offers=" + ordinaryInfinity);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot exercise actual enchanting table", e);
        }
        if (source.isSilent()) Dev.log(source.getServer(), "[TLDB CHECK] BARD COMPLETE");
        Component complete = Component.literal("[TLDB CHECK] BARD COMPLETE");
        if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer actualPlayer)
            actualPlayer.sendSystemMessage(complete);
        else source.sendSuccess(() -> complete, false);
        return 1;
    }
}
