package pewdoloco.tldb;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

/**
 * Уникальные находки (custom_data {tldb_unique:"id"}): каждая выпадает один раз на мир — кто первым открыл сундук
 * или разбил останки, тот и забрал. Учёт — в табло «tldb.unique» (держатель = id, 1 = уже выпал).
 * Сбросить для проверки: /scoreboard players reset * tldb.unique.
 * Утеряна (сгорела, упала в пустоту, исчезла на земле, сломалась) — отметка снимается, и вещь снова может выпасть
 * в любом ещё не открытом сундуке или неразбитых останках.
 * <p>Личные ({@link #PERSONAL}, сейчас — свёрток лембаса): по одной на каждого игрока. Выпадают тому, кто открыл
 * сундук/разбил останки, если у него своей ещё нет; отметка — «id@uuid», в предмет пишется хозяин (tldb_owner).
 * Вещь не привязана: её можно отдать, но хозяин найдёт новую, только если эта утеряна.
 */
public final class UniqueLoot {
    public static final String KEY = "tldb_unique";
    private static final String OBJECTIVE = "tldb.unique";
    public static final String OWNER = "tldb_owner";
    private static final java.util.Set<String> PERSONAL = java.util.Set.of(LembasBag.ID);

    private UniqueLoot() {}

    /** Из CommonHooks.modifyLoot: уже выпавшие уникальные — убрать, новые — отметить. */
    public static void filter(ObjectArrayList<ItemStack> loot, MinecraftServer server, net.minecraft.world.entity.Entity opener) {
        if (server == null) return;
        for (int i = loot.size() - 1; i >= 0; i--) {
            ItemStack s = loot.get(i);
            CustomData data = s.get(DataComponents.CUSTOM_DATA);
            if (data == null || !data.contains(KEY)) continue;
            String id = data.copyTag().getString(KEY);
            if (id.isEmpty()) continue;
            boolean personal = PERSONAL.contains(id);
            if (personal && !(opener instanceof net.minecraft.world.entity.player.Player)) {
                loot.remove(i); // личная — только игроку
                continue;
            }
            String key = personal ? id + "@" + opener.getUUID() : id;
            Scoreboard sb = server.getScoreboard();
            Objective obj = objective(sb);
            ScoreHolder holder = ScoreHolder.forNameOnly(key);
            var info = sb.getPlayerScoreInfo(holder, obj);
            if (info != null && info.value() > 0) {
                loot.remove(i);
            } else {
                if (personal) {
                    int others = 0; // сколько игроков уже нашли свою — чтобы у второго был другой вид
                    for (ScoreHolder h : sb.getTrackedPlayers()) {
                        var hi = sb.getPlayerScoreInfo(h, obj);
                        if (h.getScoreboardName().startsWith(id + "@") && hi != null && hi.value() > 0) others++;
                    }
                    CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, s,
                            t -> t.putString(OWNER, opener.getUUID().toString()));
                    if (LembasBag.ID.equals(id)) LembasBag.dress(s, (int) Math.floorMod(server.overworld().getSeed(), 97L) + others);
                }
                sb.getOrCreatePlayerScore(holder, obj).set(1);
                com.mojang.logging.LogUtils.getLogger().info("[tldb] уникальная находка выпала: {}", key);
            }
        }
    }

    /** id уникальной находки или null. */
    public static String idOf(ItemStack s) {
        if (s == null || s.isEmpty()) return null;
        CustomData data = s.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(KEY)) return null;
        String id = data.copyTag().getString(KEY);
        return id.isEmpty() ? null : id;
    }

    /** Ключ отметки: id, для личных — id@хозяин. null — не уникальная. */
    public static String keyOf(ItemStack s) {
        String id = idOf(s);
        if (id == null || !PERSONAL.contains(id)) return id;
        String owner = s.get(DataComponents.CUSTOM_DATA).copyTag().getString(OWNER);
        return owner.isEmpty() ? id : id + "@" + owner;
    }

    /** Вещь утеряна — снова может выпасть (key — из {@link #keyOf}). */
    public static void release(String id, MinecraftServer server) {
        if (id == null || server == null) return;
        Scoreboard sb = server.getScoreboard();
        Objective obj = sb.getObjective(OBJECTIVE);
        if (obj == null) return;
        sb.resetSinglePlayerScore(ScoreHolder.forNameOnly(id), obj);
        com.mojang.logging.LogUtils.getLogger().info("[tldb] уникальная находка утеряна и снова может выпасть: {}", id);
    }

    private static Objective objective(Scoreboard sb) {
        Objective obj = sb.getObjective(OBJECTIVE);
        if (obj == null)
            obj = sb.addObjective(OBJECTIVE, ObjectiveCriteria.DUMMY, Component.literal("Уникальные находки"),
                    ObjectiveCriteria.RenderType.INTEGER, false, null);
        return obj;
    }
}
