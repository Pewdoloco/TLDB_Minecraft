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
 * Звук шлёт сервер только владельцу; ближе 6 блоков шахтёра и так слышно. Вдобавок (в шуме звук теряется):
 * Ухо светится, пока слышит (custom_model_data 2, гаснет через 1,5 с после последнего удара), а из ближней к тебе
 * стены в сторону копающего сыплется пыль — видно направление.
 * Удары идут в канал «Голос»: в основной руке Ухо приглушает всё остальное (клиент, client.DeepEarHushMixin).
 * Проверка (dev): /function tldb_testkit:ear_test — шахтёр в 12 блоках копает к тебе; удары — в строку над хотбаром.
 */
public final class DeepEar {
    public static final String ID = "deep_ear";
    public static final String DEBUG_TAG = "tldb.dbg_ear";
    private static final double MIN = 6, MAX = 32;
    /** Не чаще одного удара на шахтёра в 0,5 с. */
    private static final Map<Mob, Long> LAST = new WeakHashMap<>();
    /** Владелец → до какого тика Ухо светится. */
    private static final Map<java.util.UUID, Long> HEARD = new java.util.concurrent.ConcurrentHashMap<>();
    private static final net.minecraft.world.item.component.CustomModelData IDLE = new net.minecraft.world.item.component.CustomModelData(1),
            ACTIVE = new net.minecraft.world.item.component.CustomModelData(2);

    /** Из DwellerBlade (раз в 0,5 с, по инвентарю): Ухо светится, пока недавно слышало удар. */
    public static void updateLook(ServerPlayer p, ItemStack s, long now) {
        Long until = HEARD.get(p.getUUID());
        var want = until != null && now <= until ? ACTIVE : IDLE;
        if (!want.equals(s.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA)))
            s.set(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA, want);
    }

    private DeepEar() {}

    /** Пыль сыплется из ближней к владельцу стены на линии к копающему (видна только ему). */
    private static void dust(ServerLevel level, ServerPlayer p, BlockPos block) {
        net.minecraft.world.phys.Vec3 eye = p.getEyePosition();
        net.minecraft.world.phys.Vec3 to = net.minecraft.world.phys.Vec3.atCenterOf(block);
        net.minecraft.world.phys.Vec3 dir = to.subtract(eye).normalize();
        net.minecraft.world.phys.Vec3 end = eye.add(dir.scale(Math.min(8, eye.distanceTo(to))));
        var hit = level.clip(new net.minecraft.world.level.ClipContext(eye, end, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, p));
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return;
        BlockState wall = level.getBlockState(hit.getBlockPos());
        net.minecraft.world.phys.Vec3 at = hit.getLocation().subtract(dir.scale(0.1));
        level.sendParticles(p, new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.FALLING_DUST, wall),
                true, at.x, at.y, at.z, 5, 0.25, 0.25, 0.25, 0);
    }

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
            p.connection.send(new ClientboundSoundPacket(Holder.direct(state.getSoundType().getHitSound()), SoundSource.VOICE,
                    block.getX() + 0.5, block.getY() + 0.5, block.getZ() + 0.5, 2.0F, 0.6F, level.random.nextLong()));
            HEARD.put(p.getUUID(), now + 30);
            for (InteractionHand h : InteractionHand.values()) if (is(p.getItemInHand(h))) updateLook(p, p.getItemInHand(h), now);
            dust(level, p, block);
            if (p.getTags().contains(DEBUG_TAG))
                p.displayClientMessage(Component.literal("[отладка] ухо: удар кирки в " + (int) d + " бл. ("
                        + state.getBlock().getName().getString() + ")").withStyle(net.minecraft.ChatFormatting.GOLD), true);
        }
    }
}
