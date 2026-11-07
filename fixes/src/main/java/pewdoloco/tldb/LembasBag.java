package pewdoloco.tldb;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * «Свёрток лембаса» (уникальная находка, кожа с custom_data tldb_unique:"lembas_bag") — дорожный запас еды.
 * <ul>
 *   <li>Наполнение — безвозвратно: еду (любую, в том числе блюда Farmer's Delight) кладёшь на суму в инвентаре
 *       (взял стопку и кликнул по суме). Запас — в единицах сытости, до {@value #CAP} (две полные шкалы);
 *       виден полоской прочности. Миски и бутылки от блюд возвращаются.</li>
 *   <li>Сырое мясо и рыба, а также еда с вредными эффектами (гнилая плоть, паучий глаз…) кладутся, но «портят» суму:
 *       пока сума не опустеет, еда из неё отравляет (отравление 5 с и голод 15 с).</li>
 *   <li>ПКМ — поесть: сразу, без долгой анимации, сколько не хватает до полной шкалы, с хорошим насыщением.
 *       Сытость и насыщение «одного приёма» видны, как у обычной еды (компонент FOOD, {@link #syncFood}).</li>
 * </ul>
 */
public final class LembasBag {
    public static final String ID = "lembas_bag";
    public static final int CAP = 40;
    private static final float SATURATION = 0.8F;
    private static final TagKey<Item> RAW_MEAT = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "foods/raw_meat"));
    private static final TagKey<Item> RAW_FISH = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "foods/raw_fish"));

    private LembasBag() {}

    /** Вид личного свёртка: имя и первая строка описания (вторая — общая). */
    private static final String[][] VARIANTS = {
            {"Свёрток лембаса", "Лёгок, как лист, и сытен, как дом."},
            {"Дорожный хлеб эльфов", "Пахнет мэллорном и мёдом."},
            {"Путевой свёрток", "Узел завязан так, как не вяжут люди."},
            {"Свёрток из Лориэна", "Лист всё ещё зелёный, хоть пекли его давно."},
            {"Хлеб в серебряном листе", "Одной лепёшки хватало на день пути."},
            {"Свёрток странника", "Кто-то нёс его далеко — и не донёс."},
    };

    /** Найденный свёрток получает свой вид (n — номер варианта по кругу: у разных игроков разные). */
    public static void dress(ItemStack bag, int n) {
        String[] v = VARIANTS[Math.floorMod(n, VARIANTS.length)];
        bag.set(DataComponents.CUSTOM_NAME, Component.literal(v[0])
                .withStyle(s -> s.withItalic(false).withColor(net.minecraft.ChatFormatting.GOLD)));
        bag.set(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                Component.literal(v[1]).withStyle(s -> s.withItalic(true).withColor(net.minecraft.ChatFormatting.GRAY)),
                Component.literal("Но не всякую снедь он примет без следа.")
                        .withStyle(s -> s.withItalic(true).withColor(net.minecraft.ChatFormatting.GRAY)))));
    }

    public static boolean is(ItemStack s) {
        return ID.equals(UniqueLoot.idOf(s));
    }

    public static int stored(ItemStack bag) {
        return Math.max(0, CAP - bag.getDamageValue());
    }

    private static void setStored(ItemStack bag, int n) {
        bag.setDamageValue(CAP - Math.max(0, Math.min(CAP, n)));
        syncFood(bag);
    }

    /**
     * Свёрток выглядит для игры как еда: сытость = весь запас (полный — {@value #CAP}, две шкалы), насыщение — как при
     * еде из свёртка. Так подсказка (AppleSkin) показывает, сколько осталось, а полоска — насколько он полон.
     * Пустой — не еда. Само поедание — наше (ПКМ, сразу, не больше, чем не хватает до полной шкалы).
     */
    public static void syncFood(ItemStack bag) {
        int n = stored(bag);
        FoodProperties want = n <= 0 ? null : new FoodProperties(n, n * SATURATION * 2.0F, false, 1.6F, java.util.Optional.empty(), java.util.List.of());
        FoodProperties cur = bag.get(DataComponents.FOOD);
        if (want == null) {
            if (cur != null) bag.remove(DataComponents.FOOD);
        } else if (cur == null || cur.nutrition() != want.nutrition() || cur.saturation() != want.saturation()) {
            bag.set(DataComponents.FOOD, want);
        }
    }

    /**
     * Проверка (dev, tldb_testkit:hunger): счёт tldb.dbg_food игрока ≥ 0 — поставить такую сытость (0–20) и обнулить
     * насыщение, затем счёт сбрасывается. Так видно, сколько свёрток добавит сытости и насыщения (AppleSkin на шкале).
     */
    public static void debugFood(net.minecraft.server.level.ServerPlayer p) {
        var sb = p.getScoreboard();
        var obj = sb.getObjective("tldb.dbg_food");
        if (obj == null) return;
        var info = sb.getPlayerScoreInfo(p, obj);
        if (info == null) return;
        int v = Math.max(0, Math.min(20, info.value()));
        sb.resetSinglePlayerScore(p, obj);
        p.getFoodData().setFoodLevel(v);
        p.getFoodData().setSaturation(0);
        p.displayClientMessage(Component.literal("Сытость " + v + " из 20, насыщение 0"), true);
    }

    private static boolean spoiled(ItemStack bag) {
        CustomData d = bag.get(DataComponents.CUSTOM_DATA);
        return d != null && d.copyTag().getBoolean("tldb_spoiled");
    }

    private static void setSpoiled(ItemStack bag, boolean v) {
        CustomData.update(DataComponents.CUSTOM_DATA, bag, (CompoundTag t) -> t.putBoolean("tldb_spoiled", v));
    }

    private static boolean isRaw(ItemStack food, FoodProperties fp) {
        if (food.is(RAW_MEAT) || food.is(RAW_FISH)) return true;
        for (FoodProperties.PossibleEffect e : fp.effects())
            if (e.effect().getEffect().value().getCategory() == MobEffectCategory.HARMFUL) return true;
        return false;
    }

    /** Еду положили на суму (Item.overrideOtherStackedOnMe). true — клик обработан. */
    public static boolean pack(ItemStack bag, ItemStack food, Player player, SlotAccess carried) {
        FoodProperties fp = food.getFoodProperties(player);
        if (food.isEmpty() || is(food) || fp == null || fp.nutrition() <= 0) return false;
        int room = CAP - stored(bag);
        int n = Math.min(food.getCount(), room / fp.nutrition());
        if (n <= 0) {
            player.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.5F, 0.6F); // сума полна
            return true;
        }
        setStored(bag, stored(bag) + n * fp.nutrition());
        if (isRaw(food, fp)) setSpoiled(bag, true);
        ItemStack back = fp.usingConvertsTo().map(ItemStack::copy).orElse(ItemStack.EMPTY);
        food.shrink(n);
        if (!back.isEmpty()) {
            back.setCount(n);
            if (food.isEmpty()) carried.set(back);
            else if (!player.getInventory().add(back)) player.drop(back, false);
        }
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        return true;
    }

    /** ПКМ сумой (Item.use). true — поел. */
    public static boolean eat(Level level, Player player, ItemStack bag) {
        int have = stored(bag);
        var food = player.getFoodData();
        int want = 20 - food.getFoodLevel();
        if (have <= 0) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Свёрток пуст.").withStyle(net.minecraft.ChatFormatting.GRAY), true);
            return false;
        }
        if (want <= 0 || player.getCooldowns().isOnCooldown(bag.getItem())) return false;
        if (level.isClientSide) return true;
        int take = Math.min(have, want);
        food.eat(take, SATURATION);
        boolean spoiled = spoiled(bag);
        setStored(bag, have - take);
        if (spoiled) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 5 * 20, 0));
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 15 * 20, 0));
        }
        if (stored(bag) == 0) setSpoiled(bag, false);
        player.getCooldowns().addCooldown(bag.getItem(), 20);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8F, 1.0F);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5F, 0.9F + level.random.nextFloat() * 0.2F);
        if (level instanceof ServerLevel sl)
            sl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM,
                            new ItemStack(net.minecraft.world.item.Items.BREAD)),
                    player.getX(), player.getEyeY() - 0.2, player.getZ(), 8, 0.2, 0.1, 0.2, 0.05);
        return true;
    }
}
