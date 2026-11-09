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
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * «Глубже — крепче порода»: игрок копает камень, глубинную породу и руду медленнее ниже Y {@value #TOP}, линейно
 * до Y {@value #BOTTOM}. На дне множитель зависит от кирки: деревянная/каменная/золотая ×0.5, железная ×0.7,
 * алмазная ×0.85, незеритовая — без штрафа. Мобов не трогает (только Player.getDigSpeed, DeepRockDigMixin).
 * <p>
 * «Кирка мастера глубин» (уникальная, tldb_unique:"depth_pick") — без штрафа; там, где порода крепка, под ней
 * разбитый камень звенит (DeepRockBreakMixin).
 */
public final class DeepRock {
    public static final String PICK = "depth_pick";
    public static final int TOP = 0, BOTTOM = -64;
    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, ResourceLocation.parse("c:ores"));
    private static final TagKey<Block> COBBLE = TagKey.create(Registries.BLOCK, ResourceLocation.parse("c:cobblestones"));
    /** Подсказка «камень неподатлив» — не чаще раза в 10 минут на игрока. */
    private static final long HINT_GAP = 20L * 60 * 10;
    private static final Map<UUID, Long> HINTED = new ConcurrentHashMap<>();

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
        if (PICK.equals(UniqueLoot.idOf(tool))) return 1.0;
        if (!(tool.getItem() instanceof TieredItem ti)) return 0.5;
        Tier t = ti.getTier();
        if (t == Tiers.NETHERITE) return 1.0;
        if (t == Tiers.DIAMOND) return 0.85;
        if (t == Tiers.IRON) return 0.7;
        if (t instanceof Tiers) return 0.5; // дерево, камень, золото
        float sp = t.getSpeed(); // инструменты модов — по скорости ступени
        return sp >= 9 ? 1.0 : sp >= 8 ? 0.85 : sp >= 6 ? 0.7 : 0.5;
    }

    public static double factor(Player p, BlockState state, BlockPos pos) {
        if (!isRock(state) || p.level().dimension() != net.minecraft.world.level.Level.OVERWORLD) return 1.0;
        double d = depth(pos != null ? pos.getY() : p.getBlockY());
        if (d <= 0) return 1.0;
        return 1.0 - d * (1.0 - floor(p.getMainHandItem()));
    }

    /** Player.getDigSpeed RETURN: замедлить; на сервере — изредка смутная подсказка. */
    public static float apply(Player p, BlockState state, BlockPos pos, float speed) {
        double f = factor(p, state, pos);
        if (f >= 1.0) return speed;
        if (f <= 0.85 && p instanceof ServerPlayer sp) {
            long now = sp.level().getGameTime();
            Long last = HINTED.get(sp.getUUID());
            if (last == null || now - last > HINT_GAP || now < last) {
                HINTED.put(sp.getUUID(), now);
                sp.displayClientMessage(Component.literal("Камень здесь неподатлив.").withStyle(net.minecraft.ChatFormatting.GRAY), true);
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
            p.displayClientMessage(Component.literal("Порода: смотри на блок"), true);
            return;
        }
        BlockState s = p.level().getBlockState(bh.getBlockPos());
        double f = factor(p, s, bh.getBlockPos());
        p.displayClientMessage(Component.literal(String.format(java.util.Locale.ROOT,
                "Y %d | %s | порода: %s | скорость ×%.2f (на дне ×%.2f)", bh.getBlockPos().getY(),
                s.getBlock().getName().getString(), isRock(s) ? "да" : "нет", f, floor(p.getMainHandItem()))), true);
    }
}
