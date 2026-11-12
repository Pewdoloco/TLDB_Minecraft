package pewdoloco.tldb;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Кольчуги «истинного серебра» (mithril_*) и «лунного серебра» (ithil_*) — два уникальных комплекта с одинаковыми
 * свойствами. Бонус — от {@value #NEED} надетых частей любого из них вперемешку: мобы замечают игрока с меньшего
 * расстояния (дальность обнаружения Attract to Sound × {@value #FACTOR}, SoundAttractMithrilMixin).
 * Отклик: бонус появился — тихий хрустальный звон (слышит только сам игрок), пропал — глухой звук кольчуги.
 */
public final class MithrilSet {
    public static final int NEED = 2;
    public static final double FACTOR = 0.75;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Set<UUID> ACTIVE = new HashSet<>();

    private MithrilSet() {}

    public static boolean isPiece(ItemStack s) {
        String id = UniqueLoot.idOf(s);
        return id != null && (id.startsWith("mithril_") || id.startsWith("ithil_"));
    }

    public static int worn(LivingEntity e) {
        int n = 0;
        for (EquipmentSlot slot : ARMOR) if (isPiece(e.getItemBySlot(slot))) n++;
        return n;
    }

    public static boolean active(LivingEntity e) {
        return worn(e) >= NEED;
    }

    /**
     * Проверка (dev, тег tldb.dbg_stealth, tldb_testkit:stealth_test): над хотбаром — с какого расстояния ближайший
     * враждебный моб (до 48 бл.) заметит игрока сейчас и сколько было бы без сета. Число считает сам Attract to Sound
     * (свет, присед, движение, погода), так что сравнивать — стоя на месте, меняя только броню.
     */
    private static void debug(ServerPlayer p) {
        if (!p.getTags().contains("tldb.dbg_stealth")) return;
        net.minecraft.world.entity.Mob near = null;
        double best = Double.MAX_VALUE;
        for (net.minecraft.world.entity.Mob m : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                p.getBoundingBox().inflate(48), m -> m instanceof net.minecraft.world.entity.monster.Enemy && m.isAlive())) {
            double d = m.distanceTo(p);
            if (d < best) { best = d; near = m; }
        }
        if (near == null) {
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("Скрытность: врагов в 48 бл. нет"), true);
            return;
        }
        double r = com.example.soundattract.event.StealthDetectionEvents.getRealisticStealthDetectionRange(p, near, p.serverLevel());
        int n = worn(p);
        boolean on = n >= NEED;
        p.displayClientMessage(net.minecraft.network.chat.Component.literal(String.format(java.util.Locale.ROOT,
                "[stealth_test] Частей серебра: %d | заметит с %.1f бл.%s | до моба %.1f", n, r,
                on ? String.format(java.util.Locale.ROOT, " (без сета %.1f)", r / FACTOR) : "", best)), true);
    }

    /** Раз в полсекунды для каждого игрока (из DwellerBlade.tick). */
    public static void tick(ServerPlayer p) {
        debug(p);
        boolean on = active(p);
        if (!(on ? ACTIVE.add(p.getUUID()) : ACTIVE.remove(p.getUUID()))) return;
        if (on) {
            p.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.2F);
            p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.0F);
        } else {
            p.playNotifySound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 1.0F, 0.5F);
        }
        Dev.log(p.server, "[tldb] сет серебра у {}: {}", p.getScoreboardName(), on ? "вкл" : "выкл");
    }
}
