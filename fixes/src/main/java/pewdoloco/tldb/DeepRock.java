package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * «Глубже — крепче порода»: игрок копает камень, глубинную породу и руду медленнее ниже Y {@value #TOP}, линейно
 * до Y {@value #BOTTOM}. На дне множитель зависит от кирки: деревянная/каменная/золотая ×0.5, железная ×0.7,
 * алмазная ×0.85, незеритовая ×0.7 (как железная, WorldTier). Мобов не трогает (только Player.getDigSpeed, DeepRockDigMixin).
 * <p>
 * «Кирка мастера глубин» (уникальная, tldb_unique:"depth_pick") — ниже Y TOP породу копает быстрее, до ×{@value #PICK_DEEP}
 * на дне, и разбитый ею камень звенит (DeepRockBreakMixin); выше Y TOP — медленнее по любому блоку, до
 * ×{@value #PICK_SURFACE} на Y {@value #PICK_HIGH}; вне Верхнего мира — сразу ×{@value #PICK_SURFACE}.
 */
public final class DeepRock {
    public static final String PICK = "depth_pick";
    public static final int TOP = 40, BOTTOM = -64;
    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, ResourceLocation.parse("c:ores"));
    private static final TagKey<Block> COBBLE = TagKey.create(Registries.BLOCK, ResourceLocation.parse("c:cobblestones"));
    /** Подсказка «камень неподатлив» — не чаще раза в 10 минут на игрока. */
    private static final long HINT_GAP = 20L * 60 * 10;
    private static final Map<String, Long> HINTED = new ConcurrentHashMap<>();

    private DeepRock() {}

    public static boolean isRock(BlockState s) {
        return s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(ORES) || s.is(COBBLE);
    }

    /** Доля глубины: 0 на Y TOP и выше, 1 на Y BOTTOM и ниже. */
    public static double depth(int y) {
        return Math.max(0.0, Math.min(1.0, (TOP - y) / (double) (TOP - BOTTOM)));
    }

    /** Множитель скорости на дне для инструмента в руке. */
    public static double floor(ItemStack tool) {
        if (PICK.equals(UniqueLoot.idOf(tool))) return PICK_DEEP;
        if (!(tool.getItem() instanceof TieredItem ti)) return 0.5;
        Tier t = ti.getTier();
        if (t == Tiers.NETHERITE) return 0.7; // вне Незера незерит как железо (WorldTier)
        if (t == Tiers.DIAMOND) return 0.85;
        if (t == Tiers.IRON) return 0.7;
        if (t instanceof Tiers) return 0.5; // дерево, камень, золото
        float sp = t.getSpeed(); // инструменты модов — по скорости ступени
        return sp >= 9 ? 0.9 : sp >= 8 ? 0.85 : sp >= 6 ? 0.7 : 0.5;
    }

    /** Кирка мастера: на дне порода ×PICK_DEEP; над TOP медленнее, до ×PICK_SURFACE на Y PICK_HIGH. */
    public static final double PICK_DEEP = 1.25, PICK_SURFACE = 0.4;
    public static final int PICK_HIGH = TOP + 64;

    private static boolean overworld(Player p) {
        return p.level().dimension() == net.minecraft.world.level.Level.OVERWORLD;
    }

    private static double pickFactor(Player p, int y, BlockState state) {
        if (!overworld(p)) return PICK_SURFACE;
        if (y < TOP) return isRock(state) ? 1.0 + depth(y) * (PICK_DEEP - 1.0) : 1.0;
        double h = Math.max(0.0, Math.min(1.0, (y - TOP) / (double) (PICK_HIGH - TOP)));
        return 1.0 - h * (1.0 - PICK_SURFACE);
    }

    /** Глубинный сланец (сам, булыжный, руды в нём): всем кирками, кроме алмазной и кирки мастера, ещё ×SLATE. */
    public static final double SLATE = 0.6;

    public static boolean isSlate(BlockState s) {
        return isRock(s) && net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().contains("deepslate");
    }

    /** Алмазная ступень (ваниль или инструмент мода со скоростью 8–9). */
    private static boolean diamond(ItemStack tool) {
        if (!(tool.getItem() instanceof TieredItem ti)) return false;
        Tier t = ti.getTier();
        if (t instanceof Tiers) return t == Tiers.DIAMOND;
        return t.getSpeed() >= 8 && t.getSpeed() < 9;
    }

    public static double factor(Player p, BlockState state, BlockPos pos) {
        int y = pos != null ? pos.getY() : p.getBlockY();
        ItemStack tool = p.getMainHandItem();
        if (PICK.equals(UniqueLoot.idOf(tool))) return pickFactor(p, y, state);
        if (!isRock(state) || !overworld(p)) return 1.0;
        boolean slate = isSlate(state) && !diamond(tool);
        // В сланце незерит считается как железо.
        double fl = slate ? Math.min(floor(tool), 0.7) : floor(tool);
        double f = 1.0 - depth(y) * (1.0 - fl);
        return slate ? f * SLATE : f;
    }

    /** Player.getDigSpeed RETURN: замедлить; на сервере — изредка смутная подсказка. */
    public static float apply(Player p, BlockState state, BlockPos pos, float speed) {
        double f = factor(p, state, pos);
        if (f == 1.0) return speed;
        if (f <= 0.85 && p instanceof ServerPlayer sp && !WorldTier.arrivalShowing(sp)) {
            long now = sp.level().getGameTime();
            boolean pick = PICK.equals(UniqueLoot.idOf(sp.getMainHandItem()));
            String key = sp.getUUID() + (pick ? "/pick" : "/rock");
            Long last = HINTED.get(key);
            if (last == null || now - last > HINT_GAP || now < last) {
                HINTED.put(key, now);
                String text = pick ? "Кирка тяжелеет в руке — ей здесь не место." : "Камень здесь неподатлив.";
                sp.displayClientMessage(Component.literal(text).withStyle(net.minecraft.ChatFormatting.GRAY), true);
            }
        }
        return (float) (speed * f);
    }

    /** Блок разбит (ServerPlayerGameMode.destroyBlock): кирка мастера звенит там, где порода крепка. */
    public static void onBreak(ServerPlayer p, BlockPos pos, BlockState state) {
        if (!PICK.equals(UniqueLoot.idOf(p.getMainHandItem())) || !isRock(state)
                || p.level().dimension() != net.minecraft.world.level.Level.OVERWORLD) return;
        double d = depth(pos.getY());
        if (d <= 0) return;
        p.level().playSound(null, pos, SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.BLOCKS,
                (float) (0.5 + 0.5 * d), (float) (1.0 - 0.3 * d));
    }

    /** Отладка (тег tldb.dbg_rock): над хотбаром — множитель для блока под прицелом. */
    public static void debug(ServerPlayer p) {
        if (!p.getTags().contains("tldb.dbg_rock")) return;
        net.minecraft.world.phys.HitResult hit = p.pick(6.0, 0f, false);
        if (!(hit instanceof net.minecraft.world.phys.BlockHitResult bh) || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
            p.displayClientMessage(Component.literal("[rock_test] смотри на блок"), true);
            return;
        }
        BlockState s = p.level().getBlockState(bh.getBlockPos());
        // Итог от своей скорости инструмента: глубина и сланец (factor) × мир (WorldTier.digFactor).
        double f = factor(p, s, bh.getBlockPos()) * WorldTier.digFactor(p, s);
        boolean nr = WorldTier.isNetherRock(s);
        p.displayClientMessage(Component.literal(String.format(java.util.Locale.ROOT,
                "[rock_test] Y %d | %s | порода: %s%s | скорость ×%.2f (на дне ×%.2f)", bh.getBlockPos().getY(),
                s.getBlock().getName().getString(), isRock(s) || nr ? "да" : "нет",
                isSlate(s) ? " (сланец)" : nr ? " (незерская)" : "", f, floor(p.getMainHandItem()))), true);
    }
}
