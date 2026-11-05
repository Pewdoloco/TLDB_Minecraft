package pewdoloco.tldb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * «Ухо глубин» (уникальная находка, подзорная труба с custom_data tldb_unique:"deep_ear") — медный слуховой рожок гномов.
 * В руке (любой): удары кирки копающего шахтёра (цель Enhanced AI «копать к цели», в том числе Cave Dweller) в 6–32
 * блоках слышны владельцу сквозь камень — звук удара по тому самому блоку, с направлением, тише издалека.
 * Звук шлёт сервер только владельцу; ближе 6 блоков шахтёра и так слышно.
 * Проверка (dev): /function tldb_testkit:ear_test — шахтёр в 12 блоках копает к тебе; удары — в строку над хотбаром.
 */
public final class DeepEar {
    public static final String ID = "deep_ear";
    public static final String DEBUG_TAG = "tldb.dbg_ear";
    private static final double MIN = 6, MAX = 32;
    /** Не чаще одного удара на шахтёра в 0,5 с. */
    private static final Map<Mob, Long> LAST = new WeakHashMap<>();

    private DeepEar() {}

    public static boolean is(ItemStack s) {
        return ID.equals(UniqueLoot.idOf(s));
    }

    private static boolean holds(ServerPlayer p) {
        return is(p.getItemInHand(InteractionHand.MAIN_HAND)) || is(p.getItemInHand(InteractionHand.OFF_HAND));
    }

    /** Из MineTowardsTargetGoal.tick: шахтёр бьёт по блоку. */
    public static void onDig(Mob miner, BlockPos block, BlockState state) {
        if (!(miner.level() instanceof ServerLevel level) || state == null || state.isAir()) return;
        long now = level.getGameTime();
        synchronized (LAST) {
            Long last = LAST.get(miner);
            if (last != null && now - last < 10) return;
            LAST.put(miner, now);
        }
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !holds(p)) continue;
            double d = Math.sqrt(p.blockPosition().distSqr(block));
            if (d < MIN || d > MAX) continue;
            // Громкость 2.0 — звук слышен до 32 блоков, затихая с расстоянием; тон ниже — глухо, «сквозь камень».
            p.connection.send(new ClientboundSoundPacket(Holder.direct(state.getSoundType().getHitSound()), SoundSource.BLOCKS,
                    block.getX() + 0.5, block.getY() + 0.5, block.getZ() + 0.5, 2.0F, 0.6F, level.random.nextLong()));
            if (p.getTags().contains(DEBUG_TAG))
                p.displayClientMessage(Component.literal("[отладка] ухо: удар кирки в " + (int) d + " бл. ("
                        + state.getBlock().getName().getString() + ")").withStyle(net.minecraft.ChatFormatting.GOLD), true);
        }
    }
}
