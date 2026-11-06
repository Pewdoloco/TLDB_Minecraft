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

    /** Раз в полсекунды для каждого игрока (из DwellerBlade.tick). */
    public static void tick(ServerPlayer p) {
        boolean on = active(p);
        if (!(on ? ACTIVE.add(p.getUUID()) : ACTIVE.remove(p.getUUID()))) return;
        if (on) p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.6F);
        else p.playNotifySound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.5F, 0.6F);
        Dev.log(p.server, "[tldb] сет серебра у {}: {}", p.getScoreboardName(), on ? "вкл" : "выкл");
    }
}
