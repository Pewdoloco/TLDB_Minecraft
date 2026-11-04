package pewdoloco.tldb;

import net.minecraft.server.MinecraftServer;

/**
 * Режим разработки: включён, если в мире стоит датапак tldb_testkit (modsync раскладывает его только при "dev": true
 * в modpack.json, в релизе убирает). Отладочные логи и проверочные команды — только в dev.
 */
public final class Dev {
    private static volatile boolean on, checked;
    private static volatile long checkedAt;

    private Dev() {}

    public static boolean on(MinecraftServer server) {
        long now = server.getTickCount();
        if (!checked || now - checkedAt > 200 || now < checkedAt) {
            checked = true;
            on = server.getPackRepository().getSelectedIds().contains("file/tldb_testkit");
            checkedAt = now;
        }
        return on;
    }

    /** Строка в лог сервера — только в dev. */
    public static void log(MinecraftServer server, String format, Object... args) {
        if (on(server)) com.mojang.logging.LogUtils.getLogger().info(format, args);
    }
}
