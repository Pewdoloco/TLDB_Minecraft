package pewdoloco.tldb;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Наблюдение за шахтёрами (/function tldb:debug/miners_watch — тег {@link MinerSenses#DEBUG_TAG}), по образцу dweller_watch.
 * Раз в секунду: строка над хотбаром (сколько шахтёров среди зомби в 64 блоках, что делает ближний), подсветка всех шахтёров
 * в 64 блоках; в чат — смена состояния шахтёров в 24 блоках и каждый сломанный блок в 32 блоках (что, чем выбран, чей).
 */
public final class MinersWatch {
    private static final double RANGE = 64;
    private static final double EVENT_RANGE = 24;
    private static final double BREAK_RANGE = 32;
    private static final Map<Mob, String> LAST_STATE = new WeakHashMap<>();

    private MinersWatch() {}

    private static boolean watching(ServerPlayer p) {
        return p.getTags().contains(MinerSenses.DEBUG_TAG);
    }

    public static boolean isWatchedMiner(Mob m) {
        return m instanceof MinerFlag f && f.tldb$isMiner() && !(m instanceof CaveDwellerEntity) && m.isAlive();
    }

    /** Раз в секунду из ServerLevel.tick. */
    public static void tick(ServerLevel level) {
        if (level.getGameTime() % 20 != 0) return;
        List<ServerPlayer> watchers = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (watching(p)) watchers.add(p);
        if (watchers.isEmpty()) {
            LAST_STATE.clear();
            return;
        }
        for (ServerPlayer p : watchers) {
            List<Mob> mobs = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(RANGE), Mob::isAlive);
            int zombies = 0;
            Mob nearest = null;
            double nearestD = Double.MAX_VALUE;
            List<Mob> miners = new ArrayList<>();
            for (Mob m : mobs) {
                if (m instanceof Zombie) zombies++;
                if (!isWatchedMiner(m)) continue;
                miners.add(m);
                m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false));
                double d = m.distanceToSqr(p);
                if (d < nearestD) { nearestD = d; nearest = m; }
            }
            MutableComponent bar = Component.literal("Шахтёры в 64 бл.: ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(miners.size() + "").withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(" (зомби " + zombies
                            + (zombies > 0 ? ", " + Math.round(100.0 * countZombieMiners(miners) / zombies) + "% шахтёры" : "") + ")")
                            .withStyle(ChatFormatting.GRAY));
            if (nearest != null) {
                bar.append(Component.literal(" · ближний " + String.format("%.1f", Math.sqrt(nearestD)) + " бл.: ").withStyle(ChatFormatting.GRAY))
                        .append(Component.literal(((MinerFlag) nearest).tldb$minerState()).withStyle(ChatFormatting.WHITE));
            }
            p.displayClientMessage(bar, true);

            for (Mob m : miners) {
                String state = ((MinerFlag) m).tldb$minerState();
                String key = stateKey(state);
                String prev = LAST_STATE.put(m, key);
                if (prev != null && !prev.equals(key) && m.distanceToSqr(p) <= EVENT_RANGE * EVENT_RANGE) {
                    p.sendSystemMessage(Component.literal("[шахтёр " + m.getId() + ", " + String.format("%.0f", m.distanceTo(p)) + " бл.] " + state)
                            .withStyle(ChatFormatting.DARK_AQUA));
                }
            }
        }
    }

    private static int countZombieMiners(List<Mob> miners) {
        int n = 0;
        for (Mob m : miners) if (m instanceof Zombie) n++;
        return n;
    }

    /** «настороже 21 с» и «настороже 20 с» — одно состояние, не спамить. */
    private static String stateKey(String state) {
        return state.replaceAll("\\d+ с", "").trim();
    }

    /** Сломан блок шахтёром: how — «ход вперёд», «лучи EAI», «на звук». */
    public static void reportBreak(Mob miner, BlockPos pos, BlockState state, String how) {
        if (!(miner.level() instanceof ServerLevel level) || state == null) return;
        Vec3 at = Vec3.atCenterOf(pos);
        String whose = PlacedBlocks.isRecent(level, pos) ? "блок игрока" : "порода/мир";
        for (ServerPlayer p : level.players()) {
            if (!watching(p) || p.position().distanceToSqr(at) > BREAK_RANGE * BREAK_RANGE) continue;
            p.sendSystemMessage(Component.literal("[шахтёр " + miner.getId() + "] сломал ").withStyle(ChatFormatting.GRAY)
                    .append(state.getBlock().getName().withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" · " + how + " · " + whose + " · " + String.format("%.0f", p.position().distanceTo(at)) + " бл. от тебя")
                            .withStyle(ChatFormatting.GRAY)));
        }
    }
}
