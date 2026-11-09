package pewdoloco.tldb;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * «Незерит по мирам»: вещь сильна только в своём мире. Незеритовые инструменты, оружие и броня вне Незера
 * (Верхний мир, Энд) — как железные; алмазные в Незере — как железные. Огнестойкость и прочность не трогаем.
 * <ul>
 *   <li>Скорость копания — отношение скорости железного двойника к своей (DeepRockDigMixin).</li>
 *   <li>Урон в руке, защита, стойкость, сопротивление отбрасыванию — разница с железным двойником,
 *       временными модификаторами на игроке, каждый тик.</li>
 *   <li>Отклик: штраф включился — строка над хотбаром; в подсказке ослабленной вещи — серая строка
 *       (WorldTierTooltipMixin). Цифры атрибутов в подсказке остаются ванильными.</li>
 * </ul>
 * Уникальные находки (tldb_unique) не затрагиваются — у них свои правила.
 */
public final class WorldTier {
    private static final ResourceLocation DAMAGE = id("tier_damage"), ARMOR = id("tier_armor"),
            TOUGH = id("tier_toughness"), KNOCK = id("tier_knockback");
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<UUID, Boolean> ACTIVE = new ConcurrentHashMap<>();
    /** Строка над хотбаром — не чаще раза в минуту (иначе мигает при прокрутке хотбара). */
    private static final Map<UUID, Long> HINTED = new ConcurrentHashMap<>();

    private WorldTier() {}

    private static ResourceLocation id(String p) {
        return ResourceLocation.fromNamespaceAndPath("tldb", p);
    }

    /** Железный двойник ослабленной в этом мире вещи, иначе null. */
    public static Item weakAs(ItemStack s, Level level) {
        if (s.isEmpty() || UniqueLoot.idOf(s) != null) return null;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(s.getItem());
        if (!"minecraft".equals(key.getNamespace())) return null;
        String path = key.getPath();
        boolean nether = level.dimension() == Level.NETHER;
        String rest;
        if (!nether && path.startsWith("netherite_")) rest = path.substring("netherite_".length());
        else if (nether && path.startsWith("diamond_")) rest = path.substring("diamond_".length());
        else return null;
        Item iron = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("iron_" + rest));
        return iron == Items.AIR ? null : iron;
    }

    private static double sum(ItemAttributeModifiers mods, Holder<Attribute> attr, EquipmentSlot slot) {
        double[] v = {0};
        mods.forEach(slot, (a, m) -> {
            if (a.equals(attr) && m.operation() == AttributeModifier.Operation.ADD_VALUE) v[0] += m.amount();
        });
        return v[0];
    }

    /** Насколько вещь в слоте сильнее железного двойника по атрибуту (≤ 0 — штрафа нет). */
    private static double excess(ItemStack s, Item iron, Holder<Attribute> attr, EquipmentSlot slot) {
        ItemAttributeModifiers own = s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        ItemAttributeModifiers base = iron.components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return Math.max(0, sum(own, attr, slot) - sum(base, attr, slot));
    }

    /** Множитель скорости копания (Player.getDigSpeed): ослабленный инструмент копает как железный. */
    public static float dig(Player p, BlockState state, float speed) {
        ItemStack tool = p.getMainHandItem();
        Item iron = weakAs(tool, p.level());
        if (iron == null) return speed;
        float own = tool.getDestroySpeed(state);
        if (own <= 1.0F) return speed;
        return speed * Math.min(1.0F, new ItemStack(iron).getDestroySpeed(state) / own);
    }

    /** Каждый тик для каждого игрока (DwellerBlade.tick). */
    public static void tick(ServerPlayer p) {
        Level lv = p.level();
        double dmg = 0, armor = 0, tough = 0, knock = 0;
        boolean any = false;
        ItemStack hand = p.getMainHandItem();
        Item ironHand = weakAs(hand, lv);
        if (ironHand != null) {
            dmg = excess(hand, ironHand, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND);
            any = true;
        }
        for (EquipmentSlot slot : WORN) {
            ItemStack s = p.getItemBySlot(slot);
            Item iron = weakAs(s, lv);
            if (iron == null) continue;
            any = true;
            armor += excess(s, iron, Attributes.ARMOR, slot);
            tough += excess(s, iron, Attributes.ARMOR_TOUGHNESS, slot);
            knock += excess(s, iron, Attributes.KNOCKBACK_RESISTANCE, slot);
        }
        set(p, Attributes.ATTACK_DAMAGE, DAMAGE, -dmg);
        set(p, Attributes.ARMOR, ARMOR, -armor);
        set(p, Attributes.ARMOR_TOUGHNESS, TOUGH, -tough);
        set(p, Attributes.KNOCKBACK_RESISTANCE, KNOCK, -knock);
        Boolean was = ACTIVE.put(p.getUUID(), any);
        long now = lv.getGameTime();
        Long last = HINTED.get(p.getUUID());
        if (any && !Boolean.TRUE.equals(was) && (last == null || now - last > 1200 || now < last)) {
            HINTED.put(p.getUUID(), now);
            String text = lv.dimension() == Level.NETHER ? "Алмаз тускнеет в здешнем жару." : "Незерит тускнеет вдали от пламени.";
            p.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.GRAY), true);
        }
        debug(p, dmg, armor, tough, knock);
    }

    private static void set(Player p, Holder<Attribute> attr, ResourceLocation id, double amount) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        AttributeModifier cur = inst.getModifier(id);
        if (amount == 0) {
            if (cur != null) inst.removeModifier(id);
            return;
        }
        if (cur != null && cur.amount() == amount) return;
        inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
    }

    /** Строка подсказки для вещи, ослабленной в мире игрока (WorldTierTooltipMixin), иначе null. */
    public static Component tooltip(ItemStack s, Player p) {
        if (p == null || weakAs(s, p.level()) == null) return null;
        String text = p.level().dimension() == Level.NETHER ? "Тускнеет в чужом жару." : "Тускнеет вдали от родного пламени.";
        return Component.literal(text).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
    }

    /** Отладка (тег tldb.dbg_tier): над хотбаром — итог штрафа и атрибуты игрока. Раз в 10 тиков. */
    private static void debug(ServerPlayer p, double dmg, double armor, double tough, double knock) {
        if (!p.getTags().contains("tldb.dbg_tier") || p.level().getGameTime() % 10 != 3) return;
        p.displayClientMessage(Component.literal(String.format(java.util.Locale.ROOT,
                "%s | урон %.1f (−%.1f) | защита %.0f (−%.0f) | стойкость %.0f (−%.0f) | отбрасывание −%.1f",
                p.level().dimension().location().getPath(), p.getAttributeValue(Attributes.ATTACK_DAMAGE), dmg,
                p.getAttributeValue(Attributes.ARMOR), armor, p.getAttributeValue(Attributes.ARMOR_TOUGHNESS), tough, knock)), true);
    }
}
