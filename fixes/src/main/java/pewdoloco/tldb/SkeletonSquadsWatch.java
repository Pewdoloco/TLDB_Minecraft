package pewdoloco.tldb;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.level.Level;

/** Dev-наблюдение за появлением отрядов и захватом цели на полигоне. */
public final class SkeletonSquadsWatch {
    public static final String SQUAD = "tldb.skeleton_squad";
    public static final String WATCH = "tldb.dbg_squads";
    public static final String FAST = "tldb.dbg_squads_fast";
    private static final String ARENA = "tldb.dbg_squads_arena";
    private static final String TEST = "tldb.test11";
    private static final int MAX_HOSTILE = 160;
    private static final Map<ServerLevel, Wave> pendingWaves = new WeakHashMap<>();

    private record Wave(BlockPos start, int size) {}

    private SkeletonSquadsWatch() {}

    public static boolean fast(ServerLevel level) {
        return level.dimension().equals(Level.OVERWORLD) && night(level) && Dev.on(level.getServer())
                && level.players().stream().anyMatch(p -> p.getTags().contains(FAST) && canTestSpawn(p));
    }

    public static void spawned(ServerLevel level, Entity entity) {
        if (!entity.isAlive() || level.getEntity(entity.getUUID()) != entity) return;
        if (level.players().stream().noneMatch(p -> p.getTags().contains(WATCH)) || !Dev.on(level.getServer())) return;
        pendingWaves.compute(level, (world, wave) -> wave == null
                ? new Wave(entity.blockPosition(), 1) : new Wave(wave.start(), wave.size() + 1));
    }

    public static void tick(ServerLevel level) {
        Wave wave = pendingWaves.remove(level);
        if (level.players().isEmpty() || !Dev.on(level.getServer())) return;
        if (wave != null) {
            for (ServerPlayer player : level.players()) {
                if (!player.getTags().contains(WATCH)) continue;
                player.sendSystemMessage(Component.literal("[скелеты] Естественный спавн: " + wave.size()
                        + " · " + wave.start().toShortString()));
            }
        }
        if (level.getGameTime() % 20 != 11) return;
        for (ServerPlayer player : level.players()) {
            if (player.getTags().contains(ARENA)) {
                var squad = level.getEntitiesOfClass(AbstractSkeleton.class, player.getBoundingBox().inflate(32),
                        mob -> mob.isAlive() && mob.getTags().contains(TEST) && mob.getTags().contains(SQUAD));
                if (squad.isEmpty()) {
                    player.removeTag(ARENA);
                } else {
                    long aiming = squad.stream().filter(mob -> mob.getTarget() == player).count();
                    long drawing = squad.stream().filter(mob -> mob.getTarget() == player && mob.isUsingItem()).count();
                    player.displayClientMessage(Component.literal("[полигон] Скелетов " + squad.size()
                            + " · выбрали тебя " + aiming + " · натягивают лук " + drawing), true);
                    continue;
                }
            }
            if (!player.getTags().contains(WATCH)) continue;
            int near = level.getEntitiesOfClass(AbstractSkeleton.class, player.getBoundingBox().inflate(64),
                    mob -> mob.distanceToSqr(player) <= 4096 && mob.isAlive()
                            && mob.getTags().contains(SQUAD) && !mob.getTags().contains(TEST)).size();
            int hostile = mcjty.incontrol.InControl.setup.cache.getCountHostile(level);
            player.displayClientMessage(Component.literal("[скелеты] Рядом " + near + " · враги "
                    + hostile + "/" + MAX_HOSTILE + " · " + conditions(level, player, hostile)), true);
        }
    }

    private static boolean night(ServerLevel level) {
        long time = level.getDayTime() % 24000;
        return time >= 13000 && time <= 22999;
    }

    private static boolean canTestSpawn(ServerPlayer player) {
        return !player.isCreative() && !player.isSpectator();
    }

    private static String conditions(ServerLevel level, ServerPlayer player, int hostile) {
        if (!GameplayModules.enabled(level, "#skeleton_volley")) return "модуль выключен";
        if (!level.dimension().equals(Level.OVERWORLD)) return "нужен Верхний мир";
        if (!canTestSpawn(player)) return "для проверки нужен режим выживания";
        if (!night(level)) return "ждём ночь";
        if (hostile >= MAX_HOSTILE) return "достигнут лимит врагов";
        return fast(level) ? "ускорено: бросок каждую секунду" : "обычная частота · ищи открытое место";
    }
}
