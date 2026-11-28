package pewdoloco.tldb;

import com.mojang.authlib.GameProfile;
import io.github.flemmli97.improvedmobs.api.datapack.EntityOverridesManager;
import io.github.flemmli97.improvedmobs.common.config.Config;
import io.github.flemmli97.improvedmobs.common.utils.EntityFlags;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.util.FakePlayer;
import pewdoloco.tldb.mixin.CombatPlayerAccess;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Actual item ticks/menus/equipment/hurt on unspawned fixtures; no world or real player edits. */
public final class DivingGearChecks {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] GEAR = {"divehelmet", "divechest", "divelegs", "diveboots"};
    private DivingGearChecks() {}

    public static int kit(CommandSourceStack source, boolean clear) {
        if (!Dev.on(source.getServer()) || !(source.getEntity() instanceof ServerPlayer player)) return 0;
        if (clear && player.isUnderWater()) {
            source.sendFailure(Component.literal("Сначала выйди из воды, затем убери тестовый костюм.")); return 0;
        }
        var inventory = player.getInventory();
        int marked = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var data = inventory.getItem(i).get(DataComponents.CUSTOM_DATA);
            if (data != null && data.contains("tldb_diving_test")) {
                marked++;
                if (clear) inventory.setItem(i, ItemStack.EMPTY);
            }
        }
        if (clear) { report(source, "Тестовое снаряжение убрано из инвентаря и слотов брони."); return marked; }
        if (marked > 0) { source.sendFailure(Component.literal("Тестовый комплект уже выдан.")); return 0; }
        if (inventory.items.stream().filter(ItemStack::isEmpty).count() < 4) {
            source.sendFailure(Component.literal("Освободи четыре места в инвентаре. Предметы не выдавались.")); return 0;
        }
        for (String name : GEAR) {
            var stack = gear(name); var marker = new CompoundTag(); marker.putBoolean("tldb_diving_test", true);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(marker)); inventory.add(stack);
        }
        report(source, "Комплект выдан. Надень его самостоятельно; вещи и режим игры не заменялись. Воздух: 2 минуты, заправка на воздухе. Очистка на берегу: /function tldb_testkit:v11/diving_clean");
        return 1;
    }

    private static final class Probe extends FakePlayer {
        boolean wet;
        Probe(ServerLevel level) {
            super(level, new GameProfile(UUID.randomUUID(), "TLDBDiveProbe"));
            setGameMode(GameType.SURVIVAL); getAbilities().invulnerable = false;
            ((CombatPlayerAccess) (Object) this).tldb$setSpawnProtection(0);
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(200); setHealth(200);
            setPos(1232.5, level.getMaxBuildHeight() + 32, 1216.5);
            tickCount = 100;
        }
        @Override public boolean isInvulnerableTo(DamageSource source) { return false; }
        @Override public boolean isInWater() { return wet; }
        @Override public boolean isUnderWater() { return wet; }
        @Override public boolean isEyeInFluid(TagKey<Fluid> fluid) { return wet && fluid.equals(FluidTags.WATER); }
    }

    private static ItemStack gear(String path) {
        var id = ResourceLocation.fromNamespaceAndPath("simpledivegear", path);
        require(BuiltInRegistries.ITEM.containsKey(id), "missing item " + path);
        return new ItemStack(BuiltInRegistries.ITEM.get(id));
    }

    private static void require(boolean value, String name) {
        if (!value) throw new IllegalStateException("DIVING FAIL: " + name);
    }

    private static void report(CommandSourceStack source, String text) {
        if (source.isSilent()) Dev.log(source.getServer(), "[TLDB DIVING] {}", text);
        source.sendSuccess(() -> Component.literal("[TLDB DIVING] " + text), false);
    }

    private static void equipment(Probe player) {
        try {
            var method = LivingEntity.class.getDeclaredMethod("detectEquipmentUpdates");
            method.setAccessible(true); method.invoke(player);
        } catch (ReflectiveOperationException exception) { throw new IllegalStateException(exception); }
    }

    private static void equip(Probe player, String profile) {
        var items = switch (profile) {
            case "dive" -> new ItemStack[] {gear(GEAR[0]), gear(GEAR[1]), gear(GEAR[2]), gear(GEAR[3])};
            case "iron" -> new ItemStack[] {new ItemStack(Items.IRON_HELMET), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.IRON_LEGGINGS), new ItemStack(Items.IRON_BOOTS)};
            case "diamond" -> new ItemStack[] {new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS)};
            default -> new ItemStack[] {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
        };
        for (int i = 0; i < SLOTS.length; i++) player.setItemSlot(SLOTS[i], items[i]);
        equipment(player);
    }

    private static void step(Probe player, List<ItemStack> carried) {
        player.tickCount++;
        int index = 0;
        for (var slot : SLOTS) {
            var stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) stack.getItem().inventoryTick(stack, player.level(), player, index++, false);
        }
        for (var stack : carried) stack.getItem().inventoryTick(stack, player.level(), player, index++, false);
        DivingGear.updateMovement(player);
    }

    private static float hit(ServerLevel level, DamageSource damage, float amount, String profile) {
        Probe player = new Probe(level);
        try {
            equip(player, profile.equals("enchanted_dive") ? "dive" : profile);
            if (profile.equals("enchanted_dive")) {
                var protection = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION);
                for (var slot : SLOTS) player.getItemBySlot(slot).enchant(protection, 4);
            }
            float before = player.getHealth();
            require(player.hurt(damage, amount), "hurt path rejected " + profile);
            return before - player.getHealth();
        } finally { player.discard(); }
    }

    public static int verify(CommandSourceStack source) {
        if (!Dev.on(source.getServer())) return 0;
        var level = source.getServer().overworld();
        Probe player = new Probe(level);
        int comparisons = 0;
        try {
            // Reproduce the native creative rebuild, including search and operator-only tabs.
            for (boolean op : new boolean[] {false, true, false}) {
                CreativeModeTabs.tryRebuildTabContents(FeatureFlags.DEFAULT_FLAGS, op, source.registryAccess());
                for (var tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
                    require(tab.getDisplayItems().stream().noneMatch(DivingGear::blocked), "disabled creative entry");
                    require(tab.getSearchTabDisplayItems().stream().noneMatch(DivingGear::blocked), "disabled search entry");
                }
                for (String name : GEAR) {
                    require(BuiltInRegistries.CREATIVE_MODE_TAB.stream().anyMatch(tab -> tab.getDisplayItems().stream()
                            .anyMatch(stack -> stack.is(gear(name).getItem()))), "usable creative gear missing: " + name);
                }
            }
            report(source, "PASS native creative/search rebuild op=false/true/false; usable gear retained; disabled gear hidden");
            equip(player, "dive");
            require(player.getArmorValue() == 15 && player.getAttributeValue(Attributes.ARMOR_TOUGHNESS) == 0, "iron-level armour");
            equipment(player);
            require(player.getArmorValue() == 15, "duplicate armour modifier");
            equip(player, "none"); require(player.getArmorValue() == 0, "armour persists after unequip");
            equip(player, "dive");
            var tank = player.getItemBySlot(EquipmentSlot.CHEST);
            require(tank.getMaxDamage() == 120000, "two-minute configured gauge");
            player.wet = true;
            step(player, List.of()); require(tank.getDamageValue() == 50, "one tick equals 50ms");
            require(!player.getAbilities().mayfly && !player.getAbilities().flying, "survival flight enabled");
            require(Math.abs(player.getAttributeValue(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED) - 1.5) < 0.001, "swim speed bonus");
            step(player, List.of(gear("divehelmet"), gear("divechest")));
            require(tank.getDamageValue() == 100, "spare pieces accelerated drain");
            for (int i = 2; i < 2400; i++) step(player, List.of());
            require(tank.getDamageValue() == tank.getMaxDamage() - 1 && tank.getCount() == 1, "120-second tank exhaustion without destruction");
            player.removeEffect(MobEffects.WATER_BREATHING); player.setAirSupply(120);
            step(player, List.of());
            require(!player.hasEffect(MobEffects.WATER_BREATHING) && player.getAirSupply() == 120, "empty tank still supplied air");
            CompoundTag saved = (CompoundTag) tank.save(level.registryAccess());
            ItemStack restored = ItemStack.parseOptional(level.registryAccess(), saved);
            require(restored.getDamageValue() == tank.getDamageValue(), "tank air reset on NBT reload");
            player.wet = false; step(player, List.of());
            require(player.getAttributeValue(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED) == 1, "swim speed persists on shore");
            require(tank.getDamageValue() == tank.getMaxDamage() - 101, "surface refills at configured twice rate");
            for (int i = 1; i < 1200; i++) step(player, List.of());
            require(tank.getDamageValue() == 0, "surface refill not complete after 60 seconds");
            require(player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && player.hasEffect(MobEffects.DIG_SLOWDOWN), "native dry-land weight lost");
            player.wet = true; player.removeEffect(MobEffects.NIGHT_VISION);
            step(player, List.of()); require(!player.hasEffect(MobEffects.NIGHT_VISION), "unlit suit grants night vision");
            player.setItemSlot(EquipmentSlot.HEAD, gear("divehelmetlighted")); step(player, List.of());
            require(!player.hasEffect(MobEffects.NIGHT_VISION), "disabled headlamp still grants vision");

            var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var protection = enchantments.getOrThrow(Enchantments.PROTECTION);
            var book = new ItemStack(Items.ENCHANTED_BOOK);
            var stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY); stored.set(protection, 4);
            book.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
            for (var name : GEAR) {
                ItemStack stack = gear(name);
                require(!stack.isEnchantable(), "table accepts " + name);
                var menu = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.NULL);
                menu.getSlot(0).set(stack.copy()); menu.getSlot(1).set(book.copy()); menu.createResult();
                require(menu.getSlot(2).getItem().isEmpty(), "anvil accepts protection on " + name);
                stack.enchant(protection, 4);
                require(stack.getEnchantmentLevel(protection) == 0, "command enchant still effective " + name);
            }
            report(source, "PASS air=120s refill=60s spare-safe NBT=stable armour=15 no-enchant no-night-vision");
            var recipes = level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream()
                    .filter(recipe -> recipe.id().getNamespace().equals("simpledivegear")).toList();
            require(recipes.size() == 5, "unexpected available recipes " + recipes.size());
            for (var recipe : recipes) {
                require(!DivingGear.blocked(recipe.value().getResultItem(level.registryAccess())), "disabled item craftable");
                for (var ingredient : recipe.value().getIngredients())
                    if (!ingredient.isEmpty()) require(ingredient.getItems().length > 0, "unresolved ingredient " + recipe.id());
            }
            require(Math.abs(hit(level, level.damageSources().generic(), 10, "dive")
                    - hit(level, level.damageSources().generic(), 10, "enchanted_dive")) < 0.001,
                    "forged protection changes real damage");
            report(source, "PASS five usable recipes; disabled recipes absent; forged Protection IV has no damage effect");

            for (var id : List.of("minecraft:drowned", "upgrade_aquatic:thrasher", "upgrade_aquatic:great_thrasher")) {
                var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id));
                require(type != null && type.create(level) instanceof Mob, "missing aquatic threat " + id);
                for (double difficulty : new double[] {0, 125, 250}) {
                    Mob attacker = (Mob) type.create(level);
                    try {
                        EntityOverridesManager.getInstance().applyAttributesTo(attacker, Config.create(attacker, difficulty));
                        EntityFlags.get(attacker).modifyAttributes = true;
                        float amount = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
                        var damage = level.damageSources().mobAttack(attacker);
                        float bare = hit(level, damage, amount, "none");
                        float iron = hit(level, damage, amount, "iron");
                        float dive = hit(level, damage, amount, "dive");
                        float diamond = hit(level, damage, amount, "diamond");
                        require(Math.abs(dive - iron) < 0.001 && dive < bare, "armour mismatch for " + id);
                        report(source, String.format(Locale.ROOT,
                                "DAMAGE threat=%s IM=%.0f raw=%.2f bare=%.3f iron=%.3f diving=%.3f diamond=%.3f hits20=%d",
                                id, difficulty, amount, bare, iron, dive, diamond, (int) Math.ceil(20 / dive)));
                        comparisons++;
                    } finally { attacker.discard(); }
                }
            }
            var trident = EntityType.TRIDENT.create(level);
            try {
                var damage = level.damageSources().trident(trident, null);
                float iron = hit(level, damage, 8, "iron"), dive = hit(level, damage, 8, "dive");
                require(Math.abs(iron - dive) < 0.001, "trident protection mismatch");
                report(source, String.format(Locale.ROOT, "TRIDENT base=8 iron=%.3f diving=%.3f", iron, dive));
            } finally { trident.discard(); }
            require(hit(level, level.damageSources().drown(), 2, "dive") == hit(level, level.damageSources().drown(), 2, "none"), "armour prevents drowning");
            report(source, "DIVING COMPLETE comparisons=" + comparisons + " failures=0");
            return 1;
        } finally { player.discard(); }
    }
}
