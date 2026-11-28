package pewdoloco.tldb;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * «Лук Барда» (уникальная находка, лук с custom_data tldb_unique:"bard_bow") и «Чёрная стрела» (стрела с custom_data
 * tldb_black_arrow, только находка, не уникальная).
 * <ul>
 *   <li>Чёрная стрела летит только из Лука Барда и только когда он готов (раз в {@value #COOLDOWN_S} с). Иначе её
 *       не берёт ни этот лук, ни обычный, ни арбалет — стреляют обычные стрелы (BardBowAmmoMixin).</li>
 *   <li>Выстрел чёрной стрелой: урон ×{@value #DAMAGE}, щит её не держит, за стрелой тянется дым, тетива гудит низко.</li>
 *   <li>После попадания стрела цела с шансом {@value #KEEP_CHANCE}: в блоке — торчит, её можно подобрать; в цели —
 *       падает рядом. Иначе ломается с хрустом.</li>
 *   <li>Вид лука: на тетиве тёмная метка, когда он готов и в инвентаре есть чёрная стрела (custom_model_data 2);
 *       метка появилась — тихий звук тетивы владельцу.</li>
 * </ul>
 */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class BardBow {
    public static final String ID = "bard_bow";
    public static final String ARROW_KEY = "tldb_black_arrow";
    public static final String TAG = "tldb.black_arrow";
    private static final String READY_AT = "tldb_bard_ready";
    public static final int COOLDOWN_S = 30;
    public static final double DAMAGE = 2.5;
    public static final double KEEP_CHANCE = 0.5;
    private static final String TAG_KEPT = "tldb.black_kept", TAG_BROKEN = "tldb.black_broken";
    private static final CustomModelData IDLE = new CustomModelData(1), READY = new CustomModelData(2);

    private BardBow() {}

    public static boolean isBow(ItemStack s) {
        return ID.equals(UniqueLoot.idOf(s));
    }

    public static boolean forbidsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.INFINITY) && isBow(stack);
    }

    /** Legacy/command-created Infinity stays stored for rollback, but grants no free ammunition. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void activeEnchantments(GetEnchantmentLevelEvent event) {
        if (!event.isTargetting(Enchantments.INFINITY) || !isBow(event.getStack())) return;
        event.getHolder(Enchantments.INFINITY).ifPresent(holder -> event.getEnchantments().set(holder, 0));
    }

    @SubscribeEvent
    public static void legacyTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!isBow(stack)) return;
        var stored = stack.get(DataComponents.ENCHANTMENTS);
        if (stored != null && stored.keySet().stream().anyMatch(e -> e.is(Enchantments.INFINITY)))
            event.getToolTip().add(net.minecraft.network.chat.Component.literal("Бесконечность на этом луке не действует")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    public static boolean isArrow(ItemStack s) {
        if (s == null || s.isEmpty()) return false;
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d != null && d.contains(ARROW_KEY);
    }

    /** Готов: на луке нет отметки перезарядки (её ставит выстрел, снимает сервер по времени — updateLook). */
    public static boolean ready(ItemStack bow) {
        CustomData d = bow.get(DataComponents.CUSTOM_DATA);
        return d == null || !d.contains(READY_AT);
    }

    /** Подходит ли стрела этому оружию (фильтр выбора стрел; работает и на клиенте — для натяжения). */
    public static boolean allows(ItemStack weapon, ItemStack ammo) {
        return !isArrow(ammo) || (isBow(weapon) && ready(weapon));
    }

    /** Стрела создана (ProjectileWeaponItem.createProjectile). */
    public static void onShot(Level level, net.minecraft.world.entity.LivingEntity shooter, ItemStack weapon, ItemStack ammo,
                              net.minecraft.world.entity.projectile.Projectile proj) {
        if (level.isClientSide || !isBow(weapon) || !isArrow(ammo) || !(proj instanceof AbstractArrow arrow)) return;
        arrow.setBaseDamage(arrow.getBaseDamage() * DAMAGE);
        arrow.addTag(TAG);
        long at = level.getGameTime() + COOLDOWN_S * 20L;
        CustomData.update(DataComponents.CUSTOM_DATA, weapon, (CompoundTag t) -> t.putLong(READY_AT, at));
        weapon.set(DataComponents.CUSTOM_MODEL_DATA, IDLE);
        // Зачарование «Бесконечность» не тратит стрелу minecraft:arrow — чёрную тратим сами.
        if (arrow.pickup == AbstractArrow.Pickup.CREATIVE_ONLY && shooter instanceof Player p && !p.getAbilities().instabuild) {
            Inventory inv = p.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++)
                if (isArrow(inv.getItem(i))) {
                    inv.getItem(i).shrink(1);
                    arrow.pickup = AbstractArrow.Pickup.ALLOWED;
                    break;
                }
        }
        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.5F);
        Dev.log(level.getServer(), "[tldb] чёрная стрела: урон {}", arrow.getBaseDamage());
        if (Dev.on(level.getServer()) && shooter instanceof Player p)
            p.displayClientMessage(net.minecraft.network.chat.Component.literal(String.format(java.util.Locale.ROOT,
                    "Чёрная стрела: базовый урон %.1f (обычная %.1f)", arrow.getBaseDamage(), arrow.getBaseDamage() / DAMAGE)), true);
    }

    /** Каждый тик стрелы (AbstractArrow.tick): дымный след в полёте. */
    public static void trail(AbstractArrow a, boolean inGround) {
        if (inGround || !(a.level() instanceof ServerLevel sl) || !a.getTags().contains(TAG)) return;
        sl.sendParticles(ParticleTypes.SMOKE, a.getX(), a.getY(), a.getZ(), 2, 0.02, 0.02, 0.02, 0.0);
    }

    /** Первое попадание: решить, цела ли стрела. */
    public static void roll(AbstractArrow a) {
        if (a.level().isClientSide || !a.getTags().contains(TAG) || a.getTags().contains(TAG_KEPT) || a.getTags().contains(TAG_BROKEN)) return;
        boolean keep = a.level().random.nextDouble() < KEEP_CHANCE;
        a.addTag(keep ? TAG_KEPT : TAG_BROKEN);
        if (!keep) a.pickup = AbstractArrow.Pickup.DISALLOWED;
    }

    /** После попадания в цель: стрела исчезла — целая падает рядом, сломанная хрустит. */
    public static void afterHitEntity(AbstractArrow a) {
        if (a.level().isClientSide || !a.isRemoved() || !a.getTags().contains(TAG)) return;
        if (a.getTags().contains(TAG_KEPT)) {
            if (a.pickup != AbstractArrow.Pickup.ALLOWED) return;
            ItemEntity it = new ItemEntity(a.level(), a.getX(), a.getY(), a.getZ(), a.getPickupItemStackOrigin().copyWithCount(1));
            it.setDefaultPickUpDelay();
            a.level().addFreshEntity(it);
        } else {
            snap(a);
        }
    }

    /** После попадания в блок: сломанная — исчезает с хрустом, целая — торчит. */
    public static void afterHitBlock(AbstractArrow a) {
        if (a.level().isClientSide || !a.getTags().contains(TAG_BROKEN) || a.isRemoved()) return;
        snap(a);
        a.discard();
    }

    private static void snap(AbstractArrow a) {
        if (!(a.level() instanceof ServerLevel sl)) return;
        sl.playSound(null, a.getX(), a.getY(), a.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.8F, 0.6F);
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, a.getPickupItemStackOrigin()), a.getX(), a.getY(), a.getZ(),
                6, 0.05, 0.05, 0.05, 0.05);
    }

    /** Раз в полсекунды (DwellerBlade): метка на тетиве — готов и есть чёрная стрела. */
    public static void updateLook(ServerPlayer p, ItemStack bow) {
        boolean has = false;
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize() && !has; i++) has = isArrow(inv.getItem(i));
        CustomData d = bow.get(DataComponents.CUSTOM_DATA);
        if (d != null && d.contains(READY_AT) && d.copyTag().getLong(READY_AT) <= p.level().getGameTime())
            CustomData.update(DataComponents.CUSTOM_DATA, bow, (CompoundTag t) -> t.remove(READY_AT));
        CustomModelData want = has && ready(bow) ? READY : IDLE;
        CustomModelData cur = bow.get(DataComponents.CUSTOM_MODEL_DATA);
        if (want.equals(cur)) return;
        bow.set(DataComponents.CUSTOM_MODEL_DATA, want);
        if (want == READY && cur != null)
            p.playNotifySound(SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 0.6F, 0.6F);
    }
}
