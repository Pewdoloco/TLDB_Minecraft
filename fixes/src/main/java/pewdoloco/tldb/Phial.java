package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;
import pt.gif.cave_dweller.entity.goals.Roll;

import java.util.ArrayList;
import java.util.List;

/**
 * «Фиал звёздного света» (уникальная находка, custom_data tldb_unique:"phial"). Спасение на крайний случай, не щит.
 * <ul>
 *   <li>В руке светит, как светокамень (серверный свет — tldb:dynlight/level), не прогорает.</li>
 *   <li>Заряд — только в полнолуние: ночь, Верхний мир, открытое небо. В инвентаре полный за ~4 мин, в рамке — за ~6
 *       (ночь ~8 мин — с запасом). Недобранный заряд копится до следующего полнолуния. Виден полоской прочности,
 *       фиал в рамке при зарядке искрится.</li>
 *   <li>ПКМ, когда Cave Dweller в 24 блоках видит тебя:
 *     <ul>
 *       <li>полный — он исчезает, фиал пустеет; тьма «помнит свет» 3 игровых дня (иммунитет на весь мир);</li>
 *       <li>неполный — шанс (= заряд) отогнать его (бежит, как от фонаря); заряд уходит весь;</li>
 *       <li>во время иммунитета — не действует, заряд цел: Dweller кричит, злится и бросается в погоню.
 *           Пока иммунитет, Dweller дымится, как опалённый.</li>
 *     </ul>
 *   </li>
 * </ul>
 * Сбросить иммунитет для проверки: /scoreboard players reset * tldb.phial.
 */
public final class Phial {
    public static final String ID = "phial";
    private static final double RANGE = 24;
    private static final int MAX = 100;
    private static final double PER_SECOND_HELD = MAX / 240.0, PER_SECOND_FRAME = MAX / 360.0;
    private static final long IMMUNE_TICKS = 3 * 24000L;
    private static final String OBJECTIVE = "tldb.phial", HOLDER = "#immune_until";
    private static final SoundEvent DWELLER_SCREAM = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath("cave_dweller", "dweller_hurt_1"));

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
        int ch = charge(s);
        if (ch <= 0) {
            player.displayClientMessage(Component.literal("Фиал холоден и тёмен.").withStyle(net.minecraft.ChatFormatting.GRAY), true);
            return false;
        }
        List<CaveDwellerEntity> seen = new ArrayList<>();
        for (CaveDwellerEntity d : sl.getEntitiesOfClass(CaveDwellerEntity.class, player.getBoundingBox().inflate(RANGE), CaveDwellerEntity::isAlive))
            if (d.hasLineOfSight(player)) seen.add(d);
        if (seen.isEmpty()) {
            player.displayClientMessage(Component.literal("Свет не находит, кого изгнать.").withStyle(net.minecraft.ChatFormatting.GRAY), true);
            return false;
        }
        String result;
        if (isImmune(sl)) {
            // Тьма помнит свет: фиал вспыхивает впустую, Dweller в ярости. Заряд цел.
            sl.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8F, 0.5F);
            for (CaveDwellerEntity d : seen) {
                sl.playSound(null, d.blockPosition(), DWELLER_SCREAM, SoundSource.HOSTILE, 3.0F, 0.6F);
                sl.sendParticles(ParticleTypes.ANGRY_VILLAGER, d.getX(), d.getY() + d.getBbHeight() + 0.3, d.getZ(), 5, 0.4, 0.2, 0.4, 0);
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, d.getX(), d.getY() + 1.5, d.getZ(), 20, 0.4, 0.8, 0.4, 0.02);
                d.currentRoll = Roll.CHASE;
                d.setFleeing(false);
                d.setTarget(player);
            }
            result = "не подействовал (иммунитет), Dweller в ярости";
        } else if (ch >= MAX) {
            for (CaveDwellerEntity d : seen) {
                sl.sendParticles(ParticleTypes.END_ROD, d.getX(), d.getY() + 1.5, d.getZ(), 40, 0.6, 1.2, 0.6, 0.05);
                d.disappear();
            }
            setImmuneUntil(sl, sl.getGameTime() + IMMUNE_TICKS);
            empty(s);
            sl.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.6F);
            sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 60, 1.5, 1.0, 1.5, 0.1);
            result = "изгнал, иммунитет 3 игровых дня";
        } else {
            boolean ok = sl.random.nextInt(MAX) < ch;
            empty(s);
            if (ok) {
                for (CaveDwellerEntity d : seen) {
                    sl.sendParticles(ParticleTypes.END_ROD, d.getX(), d.getY() + 1.5, d.getZ(), 15, 0.5, 1.0, 0.5, 0.03);
                    d.currentRoll = Roll.FLEE;
                    d.setTarget(player);
                }
                sl.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 1.9F);
                sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 20, 0.8, 0.6, 0.8, 0.05);
            } else {
                sl.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8F, 1.4F);
                sl.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.3, player.getZ(), 15, 0.3, 0.3, 0.3, 0.01);
            }
            result = (ok ? "отогнал" : "не хватило света") + " (заряд " + ch + "%)";
        }
        com.mojang.logging.LogUtils.getLogger().info("[tldb] фиал: {}", result);
        return true;
    }

    private static void empty(ItemStack s) {
        s.setDamageValue(MAX);
        setAcc(s, 0);
    }

    /** Раз в секунду из ServerLevel.tick: дымка на Dweller при иммунитете; зарядка в полнолуние — в инвентаре и в рамках. */
    public static void tick(ServerLevel level) {
        if (level.getGameTime() % 20 != 11 || level.dimension() != Level.OVERWORLD) return;
        if (isImmune(level)) {
            for (ServerPlayer p : level.players())
                for (CaveDwellerEntity d : level.getEntitiesOfClass(CaveDwellerEntity.class, p.getBoundingBox().inflate(48), CaveDwellerEntity::isAlive)) {
                    level.sendParticles(ParticleTypes.SMOKE, d.getX(), d.getY() + 1.6, d.getZ(), 6, 0.3, 0.7, 0.3, 0.01);
                    level.sendParticles(ParticleTypes.WHITE_ASH, d.getX(), d.getY() + 2.0, d.getZ(), 8, 0.4, 0.6, 0.4, 0);
                }
        }
        if (!level.isNight() || level.getMoonPhase() != 0) return;
        for (ServerPlayer p : level.players()) {
            if (!level.canSeeSky(p.blockPosition().above())) continue;
            Inventory inv = p.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++)
                if (charge(inv.getItem(i), PER_SECOND_HELD)) chime(level, p.blockPosition());
        }
        for (net.minecraft.world.entity.Entity e : level.getAllEntities()) {
            if (!(e instanceof net.minecraft.world.entity.decoration.ItemFrame f)) continue;
            ItemStack s = f.getItem();
            if (!is(s) || charge(s) >= MAX || !level.canSeeSky(f.blockPosition())) continue;
            ItemStack c = s.copy();
            boolean full = charge(c, PER_SECOND_FRAME);
            f.setItem(c, false);
            level.sendParticles(ParticleTypes.END_ROD, f.getX(), f.getY() + 0.3, f.getZ(), 1, 0.15, 0.15, 0.15, 0.01);
            if (full) chime(level, f.blockPosition());
        }
    }

    /** +заряд от полной луны; true — фиал только что наполнился. */
    private static boolean charge(ItemStack s, double perSecond) {
        if (!is(s) || charge(s) >= MAX) return false;
        double acc = acc(s) + perSecond;
        int whole = (int) (acc + 1e-9);
        if (whole > 0) s.setDamageValue(Math.max(0, s.getDamageValue() - whole));
        setAcc(s, acc - whole);
        return charge(s) >= MAX;
    }

    private static void chime(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    /** Иммунитет мира к фиалу (после изгнания) — в секундах игрового времени, табло tldb.phial. */
    public static boolean isImmune(ServerLevel level) {
        Scoreboard sb = level.getServer().getScoreboard();
        Objective obj = sb.getObjective(OBJECTIVE);
        if (obj == null) return false;
        var score = sb.getPlayerScoreInfo(ScoreHolder.forNameOnly(HOLDER), obj);
        return score != null && score.value() > level.getGameTime() / 20;
    }

    private static void setImmuneUntil(ServerLevel level, long tick) {
        Scoreboard sb = level.getServer().getScoreboard();
        Objective obj = sb.getObjective(OBJECTIVE);
        if (obj == null)
            obj = sb.addObjective(OBJECTIVE, ObjectiveCriteria.DUMMY, Component.literal("Фиал"), ObjectiveCriteria.RenderType.INTEGER, false, null);
        sb.getOrCreatePlayerScore(ScoreHolder.forNameOnly(HOLDER), obj).set((int) (tick / 20));
    }

    private static double acc(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d == null ? 0 : d.copyTag().getDouble("tldb_acc");
    }

    private static void setAcc(ItemStack s, double v) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, (CompoundTag t) -> t.putDouble("tldb_acc", v));
    }
}
