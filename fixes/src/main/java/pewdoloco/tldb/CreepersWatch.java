package pewdoloco.tldb;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Наблюдение за группами криперов (In Control, spawner.json, тег {@link #SQUAD_TAG}):
 * /function tldb:debug/creepers_watch — тег {@link #DEBUG_TAG}. Раз в секунду над хотбаром: криперов в мире и всех врагов
 * (как их считает In Control, против лимитов правила), групп рядом, сколько появилось с включения и что сейчас мешает.
 * В чат — каждая новая группа в 128 блоках. Группы подсвечены в 64 блоках.
 * /function tldb:debug/creepers_fast — тег {@link #FAST_TAG}: бросок правила каждую секунду вместо раза в ~минуту
 * (лимиты и условия места те же).
 */
public final class CreepersWatch {
    public static final String DEBUG_TAG = "tldb.dbg_creepers";
    public static final String FAST_TAG = "tldb.dbg_creepers_fast";
    public static final String SQUAD_TAG = "tldb.creeper_squad";
    private static final String SEEN_TAG = "tldb.cs_seen";
    // Должны совпадать с правилом в config/incontrol/spawner.json.
    private static final int MAX_CREEPERS = 30;
    private static final int MAX_HOSTILE = 160;
    private static final int MAX_Y = 40;

    private static volatile boolean fast;
    private static int squadsSinceOn;
    private static long lastSquadAt = -1;

    private CreepersWatch() {}

    /** Ускоренный режим: кто-то из игроков включил creepers_fast. */
    public static boolean fast() {
        return fast;
    }

    /** Раз в секунду из ServerLevel.tick. */
    public static void tick(ServerLevel level) {
        if (level.getGameTime() % 20 != 7) return;
        if (level.dimension() == Level.OVERWORLD) {
            boolean f = false;
            for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) if (p.getTags().contains(FAST_TAG)) f = true;
            fast = f;
        }
        List<ServerPlayer> watchers = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (p.getTags().contains(DEBUG_TAG)) watchers.add(p);
        if (watchers.isEmpty()) {
            boolean anyone = false;
            for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) if (p.getTags().contains(DEBUG_TAG)) anyone = true;
            if (!anyone) { squadsSinceOn = 0; lastSquadAt = -1; }
            return;
        }

        // Новые группы: криперы с тегом правила, которых мы ещё не видели; рядом стоящие — одна группа.
        List<Creeper> fresh = new ArrayList<>();
        List<Creeper> squad = new ArrayList<>();
        for (Entity e : level.getEntities(EntityType.CREEPER, c -> c.isAlive() && c.getTags().contains(SQUAD_TAG))) {
            Creeper c = (Creeper) e;
            squad.add(c);
            if (!c.getTags().contains(SEEN_TAG)) { c.addTag(SEEN_TAG); fresh.add(c); }
        }
        while (!fresh.isEmpty()) {
            Creeper first = fresh.remove(0);
            int n = 1;
            for (int i = fresh.size() - 1; i >= 0; i--)
                if (fresh.get(i).distanceToSqr(first) <= 8 * 8) { fresh.remove(i); n++; }
            squadsSinceOn++;
            lastSquadAt = level.getGameTime();
            for (ServerPlayer p : watchers) {
                double d = p.distanceTo(first);
                if (d > 128) continue;
                p.sendSystemMessage(Component.literal("[криперы] ").withStyle(ChatFormatting.GREEN)
                        .append(Component.literal("Появилась группа из " + n + " в " + Math.round(d) + " бл. ("
                                + first.blockPosition().toShortString() + ")").withStyle(ChatFormatting.GRAY)));
            }
        }

        int creepers = count(level, true);
        int hostile = count(level, false);
        for (ServerPlayer p : watchers) {
            int near = 0;
            double nearest = Double.MAX_VALUE;
            for (Creeper c : squad) {
                double d = c.distanceToSqr(p);
                if (d > 64 * 64) continue;
                near++;
                nearest = Math.min(nearest, d);
                c.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false));
            }
            MutableComponent bar = Component.literal("Криперы в мире ").withStyle(ChatFormatting.GRAY)
                    .append(num(creepers + "/" + MAX_CREEPERS, creepers >= MAX_CREEPERS))
                    .append(Component.literal(" · враги ").withStyle(ChatFormatting.GRAY))
                    .append(num(hostile + "/" + MAX_HOSTILE, hostile >= MAX_HOSTILE))
                    .append(Component.literal(" · из групп рядом " + near
                            + (near > 0 ? " (" + Math.round(Math.sqrt(nearest)) + " бл.)" : "")
                            + " · групп с включения " + squadsSinceOn
                            + (lastSquadAt >= 0 ? " (" + (level.getGameTime() - lastSquadAt) / 20 + " с назад)" : "")
                            + " · ").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(reason(level, p, creepers, hostile)).withStyle(ChatFormatting.WHITE));
            p.displayClientMessage(bar, true);
        }
    }

    private static MutableComponent num(String s, boolean full) {
        return Component.literal(s).withStyle(full ? ChatFormatting.RED : ChatFormatting.GOLD);
    }

    /** Что сейчас мешает группе появиться возле этого игрока. */
    private static String reason(ServerLevel level, ServerPlayer p, int creepers, int hostile) {
        if (level.dimension() != Level.OVERWORLD) return "не Верхний мир — групп нет";
        if (p.isSpectator()) return "ты в наблюдателе";
        if (creepers >= MAX_CREEPERS) return "мешает: лимит криперов в мире";
        if (hostile >= MAX_HOSTILE) return "мешает: лимит врагов в мире";
        if (p.getY() > MAX_Y + 24) return "ты слишком высоко (группы ниже Y " + MAX_Y + ")";
        return fast ? "бросок каждую секунду (ускорено)" : "ждём бросок (~раз в минуту)";
    }

    /** Как считает In Control (тот же кэш, что у правила); если его нет — сами. */
    private static int count(ServerLevel level, boolean creepersOnly) {
        try {
            var cache = mcjty.incontrol.InControl.setup.cache;
            return creepersOnly ? cache.getCount(level, EntityType.CREEPER) : cache.getCountHostile(level);
        } catch (RuntimeException | LinkageError e) {
            int n = 0;
            for (Entity x : level.getAllEntities())
                if (x.isAlive() && (creepersOnly ? x.getType() == EntityType.CREEPER
                        : x.getType().getCategory() == net.minecraft.world.entity.MobCategory.MONSTER)) n++;
            return n;
        }
    }
}
