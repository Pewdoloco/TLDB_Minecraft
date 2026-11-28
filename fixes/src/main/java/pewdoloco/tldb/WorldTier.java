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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;

import com.google.common.collect.Multimap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * «Незерит по мирам»: вещь сильна только в своём мире. Незеритовые инструменты, оружие и броня вне Незера
 * (Верхний мир, Энд) — как железные; алмазные в Незере — как железные. Огнестойкость и прочность не трогаем.
 * <ul>
 *   <li>Скорость копания вне Незера — отношение скорости железного двойника к своей; в Незере — по ступени
 *       (netherDig: алмаз ×0.5, железо ×0.4, камень/дерево ×0.3), деревянный в руке сгорает за 3 с (DeepRockDigMixin).
 *       «Незерская порода» (незерак, нилий, базальт, чернокамень, руды в незераке; не древние обломки) — всем,
 *       кроме незеритовых, ещё ×{@value #NETHER_ROCK}: незерак мягкий, без этого разница ступеней не чувствуется.</li>
 *   <li>«Родной металл»: золотые инструменты в Незере изнашиваются в {@value #GOLD_WEAR} раза медленнее
 *       (NativeGoldWearMixin), в подсказке — «В здешнем жару ему привычно.». «Своё не трогают»: золотая руда
 *       и позолоченный чернокамень, разбитые золотой киркой, не злят пиглинов (NativeGoldPiglinMixin, ownGold).</li>
 *   <li>Урон в руке, защита, стойкость, сопротивление отбрасыванию — разница с железным двойником,
 *       временными модификаторами на игроке, каждый тик.</li>
 *   <li>Отклик: при смене мира, если в инвентаре есть то, что здесь слабеет, — одна строка над хотбаром;
 *       в подсказке ослабленной вещи — серая строка (WorldTierTooltipMixin), цифры атрибутов — как у железа
 *       (WorldTierAttrTooltipMixin).</li>
 * </ul>
 * Уникальные находки (tldb_unique) не затрагиваются — у них свои правила.
 */
public final class WorldTier {
    private static final ResourceLocation DAMAGE = id("tier_damage"), ARMOR = id("tier_armor"),
            TOUGH = id("tier_toughness"), KNOCK = id("tier_knockback");
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<UUID, ResourceKey<Level>> LAST_DIM = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> BURN = new ConcurrentHashMap<>();
    private static final int WOOD_BURN = 60;
    /** Строка о смене мира: показать через ARRIVAL_SHOW тиков (экран загрузки уже закрыт) и повторить через
     *  ARRIVAL_REPEAT — висит ~4.5 с вместо 3. До ARRIVAL_END её не перебивают другие подсказки. */
    private record Arrival(String text, long at, int stage) {}
    private static final Map<UUID, Arrival> ARRIVAL = new ConcurrentHashMap<>();
    private static final int ARRIVAL_SHOW = 20, ARRIVAL_REPEAT = 50, ARRIVAL_END = 110;
    public static final double NETHER_ROCK = 0.4;
    private static final TagKey<Block> ORES_NETHERRACK = TagKey.create(Registries.BLOCK, ResourceLocation.parse("c:ores_in_ground/netherrack"));
    /** Подсказка «порода спеклась» — не чаще раза в 10 минут на игрока. */
    private static final long ROCK_HINT_GAP = 20L * 60 * 10;
    private static final Map<UUID, Long> ROCK_HINTED = new ConcurrentHashMap<>();

    private WorldTier() {}

    /** Halve only Efficiency's standard bonus, before Haste and the existing depth/world factors. */
    public static double efficiency(Player player, double value) {
        ItemStack tool = player.getMainHandItem();
        if (UniqueLoot.idOf(tool) != null) return value;
        boolean weakened = player.level().dimension() == Level.NETHER ? netherDig(tool) < 1.0
                : player.level().dimension() == Level.OVERWORLD && tool.getItem() instanceof TieredItem ti
                && ti.getTier() == Tiers.NETHERITE;
        if (!weakened) return value;
        var enchantment = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY);
        int rank = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(enchantment, tool);
        double bonus = rank > 0 ? Math.min(value, (double) rank * rank + 1) : 0;
        return value - bonus + bonus / TldbSettings.efficiencyDivisor();
    }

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
        // Полные характеристики (NeoForge): у брони они не лежат в предмете, а достраиваются из типа предмета.
        ItemAttributeModifiers own = s.getAttributeModifiers();
        ItemAttributeModifiers base = new ItemStack(iron).getAttributeModifiers();
        return Math.max(0, sum(own, attr, slot) - sum(base, attr, slot));
    }

    /** Множитель скорости копания от мира: вне Незера ослабленный инструмент копает как железный; в Незере —
     *  netherDig, а по незерской породе ещё ×NETHER_ROCK всем, кроме незерита. */
    public static double digFactor(Player p, BlockState state) {
        ItemStack tool = p.getMainHandItem();
        float own = tool.getDestroySpeed(state);
        if (own <= 1.0F) return 1.0;
        if (p.level().dimension() == Level.NETHER)
            return netherDig(tool) * (isNetherRock(state) && !netherProof(tool) ? NETHER_ROCK : 1.0);
        Item iron = weakAs(tool, p.level());
        if (iron == null) return 1.0;
        return Math.min(1.0, new ItemStack(iron).getDestroySpeed(state) / own);
    }

    /** Player.getDigSpeed (DeepRockDigMixin); на сервере — изредка смутная подсказка о незерской породе. */
    public static float dig(Player p, BlockState state, float speed) {
        double f = digFactor(p, state);
        if (f == 1.0) return speed;
        if (p instanceof ServerPlayer sp && sp.level().dimension() == Level.NETHER && isNetherRock(state)
                && !netherProof(sp.getMainHandItem())) rockHint(sp);
        return (float) (speed * f);
    }

    public static boolean isNetherRock(BlockState s) {
        return s.is(BlockTags.BASE_STONE_NETHER) || s.is(BlockTags.NYLIUM) || s.is(ORES_NETHERRACK) || s.is(Blocks.GILDED_BLACKSTONE);
    }

    /** Не вязнет в незерской породе: незеритовые, уникальные, инструменты модов незеритовой ступени (скорость ≥ 9). */
    private static boolean netherProof(ItemStack tool) {
        if (UniqueLoot.idOf(tool) != null || !(tool.getItem() instanceof TieredItem ti)) return true;
        Tier t = ti.getTier();
        if (t instanceof Tiers) return t == Tiers.NETHERITE;
        return t.getSpeed() >= 9;
    }

    private static void rockHint(ServerPlayer p) {
        if (arrivalShowing(p)) return;
        long now = p.level().getGameTime();
        Long last = ROCK_HINTED.get(p.getUUID());
        if (last != null && now - last <= ROCK_HINT_GAP && now >= last) return;
        ROCK_HINTED.put(p.getUUID(), now);
        p.displayClientMessage(Component.literal("Порода здесь спеклась от жара.").withStyle(ChatFormatting.GRAY), true);
    }

    /** Висит строка о смене мира — другие подсказки над хотбаром её не перебивают. */
    public static boolean arrivalShowing(ServerPlayer p) {
        return ARRIVAL.containsKey(p.getUUID());
    }

    /** Инструменты в Незере: незерит и золото в полную силу, алмаз x0.5, железо x0.4, камень и дерево x0.3
     *  (деревянный в руке к тому же сгорает — burnWood). Уникальные и инструменты модов — без изменений. */
    public static double netherDig(ItemStack tool) {
        if (UniqueLoot.idOf(tool) != null || !(tool.getItem() instanceof TieredItem ti)) return 1.0;
        Tier t = ti.getTier();
        if (t == Tiers.DIAMOND) return 0.5;
        if (t == Tiers.IRON) return 0.4;
        if (t == Tiers.STONE || t == Tiers.WOOD) return 0.3;
        return 1.0;
    }

    /** «Родной металл»: золотой инструмент в Незере теряет единицу прочности лишь в 1 случае из GOLD_WEAR. */
    public static final int GOLD_WEAR = 3;

    public static boolean isGold(ItemStack s) {
        return UniqueLoot.idOf(s) == null && s.getItem() instanceof TieredItem ti && ti.getTier() == Tiers.GOLD;
    }

    /** EnchantmentHelper.processDurabilityChange RETURN (NativeGoldWearMixin): износ после «Прочности». */
    public static int goldWear(ServerLevel level, ItemStack s, int amount) {
        if (level.dimension() != Level.NETHER || !isGold(s)) return amount;
        int left = 0;
        for (int i = 0; i < amount; i++) if (level.random.nextInt(GOLD_WEAR) == 0) left++;
        return left;
    }

    /** «Своё не трогают» (NativeGoldPiglinMixin): золотая руда / позолоченный чернокамень, разбитые золотой киркой,
     *  не злят пиглинов. Отклик — ближайший пиглин в 16 бл. довольно хрюкает, как над золотом. */
    public static boolean ownGold(Player p, BlockState state) {
        if (!(state.is(BlockTags.GOLD_ORES) || state.is(Blocks.GILDED_BLACKSTONE))) return false;
        ItemStack hand = p.getMainHandItem();
        if (!(hand.getItem() instanceof net.minecraft.world.item.PickaxeItem) || !isGold(hand)) return false;
        if (p.level() instanceof ServerLevel sl) {
            net.minecraft.world.entity.monster.piglin.Piglin near = null;
            double best = Double.MAX_VALUE;
            for (net.minecraft.world.entity.monster.piglin.Piglin pg : sl.getEntitiesOfClass(
                    net.minecraft.world.entity.monster.piglin.Piglin.class, p.getBoundingBox().inflate(16.0))) {
                if (pg.isAggressive()) continue;
                double d = pg.distanceToSqr(p);
                if (d < best) { best = d; near = pg; }
            }
            if (near != null)
                sl.playSound(null, near.getX(), near.getY(), near.getZ(), SoundEvents.PIGLIN_ADMIRING_ITEM, SoundSource.HOSTILE, 1.0F, 1.0F);
        }
        return true;
    }

    public static boolean isWood(ItemStack s) {
        return UniqueLoot.idOf(s) == null && s.getItem() instanceof TieredItem ti && ti.getTier() == Tiers.WOOD;
    }

    /** Ослаблена ли вещь в этом мире (подсказка, строка при смене мира). */
    public static boolean weak(ItemStack s, Level level) {
        if (weakAs(s, level) != null) return true;
        return level.dimension() == Level.NETHER && netherDig(s) < 1.0;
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
        ResourceKey<Level> dim = lv.dimension();
        ResourceKey<Level> before = LAST_DIM.put(p.getUUID(), dim);
        if (before != null && before != dim) hintOnArrival(p);
        arrivalTick(p);
        burnWood(p);
        debug(p, dmg, armor, tough, knock);
    }

    /** Сменил мир: если в инвентаре есть то, что здесь слабеет, — одна строка над хотбаром. */
    private static void hintOnArrival(ServerPlayer p) {
        Inventory inv = p.getInventory();
        boolean nether = p.level().dimension() == Level.NETHER, weak = false, wood = false;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (nether && isWood(s)) wood = true;
            else if (weak(s, p.level())) weak = true;
        }
        String text = nether
                ? (weak ? "Здешний жар не жалует вещей, кованых наверху." : wood ? "Здесь всё деревянное тлеет." : null)
                : (weak ? "Незерит тускнеет вдали от пламени." : null);
        if (text != null) ARRIVAL.put(p.getUUID(), new Arrival(text, p.level().getGameTime(), 0));
        else ARRIVAL.remove(p.getUUID());
    }

    private static void arrivalTick(ServerPlayer p) {
        Arrival a = ARRIVAL.get(p.getUUID());
        if (a == null) return;
        long age = p.level().getGameTime() - a.at();
        if (age < 0 || age >= ARRIVAL_END) {
            ARRIVAL.remove(p.getUUID());
            return;
        }
        int need = age >= ARRIVAL_REPEAT ? 2 : age >= ARRIVAL_SHOW ? 1 : 0;
        if (need <= a.stage()) return;
        ARRIVAL.put(p.getUUID(), new Arrival(a.text(), a.at(), need));
        p.displayClientMessage(Component.literal(a.text()).withStyle(ChatFormatting.GRAY), true);
    }

    /** Деревянный инструмент в руке в Незере тлеет (дымок) и через WOOD_BURN тиков сгорает. */
    private static void burnWood(ServerPlayer p) {
        ItemStack hand = p.getMainHandItem();
        if (p.level().dimension() != Level.NETHER || !isWood(hand) || p.getAbilities().instabuild) {
            BURN.remove(p.getUUID());
            return;
        }
        int t = BURN.merge(p.getUUID(), 1, Integer::sum);
        ServerLevel sl = p.serverLevel();
        if (t % 10 == 0)
            sl.sendParticles(ParticleTypes.SMOKE, p.getX(), p.getY() + 1.0, p.getZ(), 3, 0.2, 0.2, 0.2, 0.01);
        if (t < WOOD_BURN) return;
        BURN.remove(p.getUUID());
        sl.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 8, 0.2, 0.2, 0.2, 0.02);
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8F, 1.2F);
        hand.shrink(1);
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
        if (p == null) return null;
        boolean nether = p.level().dimension() == Level.NETHER;
        String text;
        if (nether && isWood(s)) text = "Тлеет в здешнем жару.";
        else if (nether && isGold(s)) text = "В здешнем жару ему привычно.";
        else if (!weak(s, p.level())) return null;
        else text = nether ? "Тускнеет в чужом жару." : "Тускнеет вдали от родного пламени.";
        return Component.literal(text).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
    }

    private static final List<Holder<Attribute>> SHOWN = List.of(
            Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE);

    /** Цифры атрибутов в подсказке (AttributeUtil.applyTextFor, WorldTierAttrTooltipMixin): у ослабленной вещи —
     *  как у железного двойника. Меняет переданную карту модификаторов одного слота. */
    public static void fixTooltip(ItemStack s, Multimap<Holder<Attribute>, AttributeModifier> map, Player p) {
        if (p == null || map.isEmpty()) return;
        Item iron = weakAs(s, p.level());
        if (iron == null) return;
        ItemAttributeModifiers base = new ItemStack(iron).getAttributeModifiers();
        for (Holder<Attribute> attr : SHOWN) {
            List<AttributeModifier> own = new ArrayList<>();
            for (AttributeModifier m : map.get(attr)) if (m.operation() == AttributeModifier.Operation.ADD_VALUE) own.add(m);
            if (own.isEmpty()) continue;
            double ironSum = 0, ownSum = 0;
            for (ItemAttributeModifiers.Entry e : base.modifiers())
                if (e.attribute().equals(attr) && e.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) ironSum += e.modifier().amount();
            for (AttributeModifier m : own) ownSum += m.amount();
            if (ownSum <= ironSum) continue;
            for (AttributeModifier m : own) map.remove(attr, m);
            if (ironSum > 0) map.put(attr, new AttributeModifier(own.get(0).id(), ironSum, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    /** Отладка (тег tldb.dbg_tier): над хотбаром — итог штрафа и атрибуты игрока. Раз в 10 тиков. */
    private static void debug(ServerPlayer p, double dmg, double armor, double tough, double knock) {
        if (!p.getTags().contains("tldb.dbg_tier") || p.level().getGameTime() % 10 != 3) return;
        p.displayClientMessage(Component.literal(String.format(java.util.Locale.ROOT,
                "[tier_test] %s | урон %.1f (−%.1f) | защита %.0f (−%.0f) | стойкость %.0f (−%.0f) | отбрасывание −%.1f",
                p.level().dimension().location().getPath(), p.getAttributeValue(Attributes.ATTACK_DAMAGE), dmg,
                p.getAttributeValue(Attributes.ARMOR), armor, p.getAttributeValue(Attributes.ARMOR_TOUGHNESS), tough, knock)), true);
    }
}
