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
 */
public final class UniqueLoot {
    public static final String KEY = "tldb_unique";
    private static final String OBJECTIVE = "tldb.unique";

    private UniqueLoot() {}

    /** Из CommonHooks.modifyLoot: уже выпавшие уникальные — убрать, новые — отметить. */
    public static void filter(ObjectArrayList<ItemStack> loot, MinecraftServer server) {
        if (server == null) return;
        for (int i = loot.size() - 1; i >= 0; i--) {
            ItemStack s = loot.get(i);
            CustomData data = s.get(DataComponents.CUSTOM_DATA);
            if (data == null || !data.contains(KEY)) continue;
            String id = data.copyTag().getString(KEY);
            if (id.isEmpty()) continue;
            Scoreboard sb = server.getScoreboard();
            Objective obj = objective(sb);
            ScoreHolder holder = ScoreHolder.forNameOnly(id);
            var info = sb.getPlayerScoreInfo(holder, obj);
            if (info != null && info.value() > 0) {
                loot.remove(i);
            } else {
                sb.getOrCreatePlayerScore(holder, obj).set(1);
                com.mojang.logging.LogUtils.getLogger().info("[tldb] уникальная находка выпала: {}", id);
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

    /** Вещь утеряна — снова может выпасть. */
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
