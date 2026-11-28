package pewdoloco.tldb;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.Map;
import java.util.WeakHashMap;

/** Adapter for Simple Diving Gear only. No global armour, light, or enchantment changes. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class DivingGear {
    private static final Map<Player, Integer> LAST_TICK = new WeakHashMap<>();
    private static final ResourceLocation SWIM = ResourceLocation.parse("tldb:diving_swim");
    private DivingGear() {}

    public static String path(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals("simpledivegear") ? id.getPath() : "";
    }

    public static boolean allowed(ItemStack stack) {
        return switch (path(stack)) {
            case "divehelmet", "divechest", "divelegs", "diveboots" -> true;
            default -> false;
        };
    }

    public static boolean blocked(ItemStack stack) {
        String name = path(stack);
        return name.startsWith("netherdive") || name.equals("divehelmetlighted");
    }

    public static EquipmentSlot slot(ItemStack stack) {
        return switch (path(stack)) {
            case "divehelmet" -> EquipmentSlot.HEAD;
            case "divechest" -> EquipmentSlot.CHEST;
            case "divelegs" -> EquipmentSlot.LEGS;
            default -> EquipmentSlot.FEET;
        };
    }

    /** Upstream ticks every carried armour piece, repeatedly draining the same worn tank. */
    public static boolean beginTick(Player player) {
        boolean worn = false;
        for (var slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
            worn |= allowed(player.getItemBySlot(slot));
        if (!worn) return false;
        synchronized (LAST_TICK) {
            Integer previous = LAST_TICK.put(player, player.tickCount);
            return previous == null || previous != player.tickCount;
        }
    }

    /** The upstream gauge is in milliseconds; one logical game tick consumes 50, not 20. */
    public static void air(ItemStack tank, Player player, boolean refill) {
        if (!path(tank).equals("divechest")) return;
        var config = com.gmail.rohzek.divegear.lib.ConfigurationManager.GENERAL;
        if (refill) {
            tank.setDamageValue(Math.max(0, tank.getDamageValue() - 50 * config.airReturnSpeed.get()));
        } else if (config.consumeAir.get()) {
            int before = tank.getDamageValue();
            tank.setDamageValue(Math.min(tank.getMaxDamage() - 1, before + 50));
            if (before < tank.getMaxDamage() - 40) player.setAirSupply(player.getMaxAirSupply());
        }
    }

    /** Ordinary aquatic movement, without granting survival players creative-flight abilities. */
    public static void updateMovement(Player player) {
        var attribute = player.getAttribute(NeoForgeMod.SWIM_SPEED);
        if (attribute == null) return;
        boolean active = player.isInWater() && !player.isSpectator()
                && path(player.getItemBySlot(EquipmentSlot.LEGS)).equals("divelegs")
                && path(player.getItemBySlot(EquipmentSlot.FEET)).equals("diveboots");
        if (active && !attribute.hasModifier(SWIM))
            attribute.addTransientModifier(new AttributeModifier(SWIM, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        else if (!active) attribute.removeModifier(SWIM);
    }

    @SubscribeEvent
    public static void movement(PlayerTickEvent.Post event) { updateMovement(event.getEntity()); }

    @SubscribeEvent
    public static void armour(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!allowed(stack)) return;
        var slot = slot(stack);
        int defence = switch (slot) { case HEAD, FEET -> 2; case CHEST -> 6; case LEGS -> 5; default -> 0; };
        event.addModifier(Attributes.ARMOR,
                new AttributeModifier(ResourceLocation.fromNamespaceAndPath("tldb", "diving_armour_" + slot.getName()),
                        defence, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.bySlot(slot));
    }

    /** Retain command/legacy components for rollback; no active enchanted protection or respiration. */
    @SubscribeEvent
    public static void enchantments(GetEnchantmentLevelEvent event) {
        if (!allowed(event.getStack()) && !blocked(event.getStack())) return;
        var stored = event.getStack().get(DataComponents.ENCHANTMENTS);
        if (stored != null) for (var enchantment : stored.keySet()) event.getEnchantments().set(enchantment, 0);
    }
}
