package pewdoloco.tldb;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

/**
 * «Фиал звёздного света» (уникальная находка, custom_data tldb_unique:"phial").
 * <ul>
 *   <li>В руке светит, как светокамень (серверный свет — tldb:dynlight/level), не прогорает.</li>
 *   <li>ПКМ полным фиалом, когда Cave Dweller в 24 блоках видит тебя, — он исчезает (как от удара под фонарём душ).
 *       Фиал пустеет.</li>
 *   <li>Заряд — от луны: фиал в инвентаре, ночь, Верхний мир, над головой открытое небо. В полнолуние полный за одну
 *       ночь (~10 мин), в половину луны — за две, в новолуние не заряжается. Заряд виден полоской прочности.</li>
 * </ul>
 */
public final class Phial {
    public static final String ID = "phial";
    private static final double RANGE = 24;
    private static final int MAX = 100;
    /** Единиц заряда в секунду при полной луне: 100 за ~600 с ночи. */
    private static final double PER_SECOND = MAX / 600.0;

    private Phial() {}

    public static boolean is(ItemStack s) {
        return ID.equals(UniqueLoot.idOf(s));
    }

    private static int charge(ItemStack s) {
        return MAX - s.getDamageValue();
    }

    /** ПКМ фиалом (из Item.use). true — действие состоялось. */
    public static boolean use(Level level, Player player, ItemStack s) {
        if (!(level instanceof ServerLevel sl)) return true;
        if (charge(s) < MAX) {
            player.displayClientMessage(Component.literal("Свет в фиале едва теплится.").withStyle(net.minecraft.ChatFormatting.GRAY), true);
            return false;
        }
        boolean any = false;
        for (CaveDwellerEntity d : sl.getEntitiesOfClass(CaveDwellerEntity.class, player.getBoundingBox().inflate(RANGE), CaveDwellerEntity::isAlive)) {
            if (!d.hasLineOfSight(player)) continue;
            sl.sendParticles(ParticleTypes.END_ROD, d.getX(), d.getY() + 1.5, d.getZ(), 40, 0.6, 1.2, 0.6, 0.05);
            d.disappear();
            any = true;
        }
        if (!any) {
            player.displayClientMessage(Component.literal("Свет не находит, кого изгнать.").withStyle(net.minecraft.ChatFormatting.GRAY), true);
            return false;
        }
        s.setDamageValue(MAX);
        setAcc(s, 0);
        sl.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.6F);
        sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 60, 1.5, 1.0, 1.5, 0.1);
        return true;
    }

    /** Раз в секунду из ServerLevel.tick: зарядка от луны — в инвентаре игрока и в рамках (на стене или на земле). */
    public static void tick(ServerLevel level) {
        if (level.getGameTime() % 20 != 11 || level.dimension() != Level.OVERWORLD || !level.isNight()) return;
        float moon = level.getMoonBrightness();
        if (moon <= 0) return;
        for (ServerPlayer p : level.players()) {
            if (!level.canSeeSky(p.blockPosition().above())) continue;
            Inventory inv = p.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++)
                if (charge(inv.getItem(i), moon)) chime(level, p.blockPosition());
        }
        for (net.minecraft.world.entity.Entity e : level.getAllEntities()) {
            if (!(e instanceof net.minecraft.world.entity.decoration.ItemFrame f)) continue;
            ItemStack s = f.getItem();
            if (!is(s) || charge(s) >= MAX || !level.canSeeSky(f.blockPosition())) continue;
            ItemStack c = s.copy();
            boolean full = charge(c, moon);
            f.setItem(c, false);
            if (full) chime(level, f.blockPosition());
        }
    }

    /** +заряд от луны; true — фиал только что наполнился. */
    private static boolean charge(ItemStack s, float moon) {
        if (!is(s) || charge(s) >= MAX) return false;
        double acc = acc(s) + PER_SECOND * moon;
        int whole = (int) (acc + 1e-9);
        if (whole > 0) s.setDamageValue(Math.max(0, s.getDamageValue() - whole));
        setAcc(s, acc - whole);
        return charge(s) >= MAX;
    }

    private static void chime(ServerLevel level, net.minecraft.core.BlockPos pos) {
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    private static double acc(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d == null ? 0 : d.copyTag().getDouble("tldb_acc");
    }

    private static void setAcc(ItemStack s, double v) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, (CompoundTag t) -> t.putDouble("tldb_acc", v));
    }
}
