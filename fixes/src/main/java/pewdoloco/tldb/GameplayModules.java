package pewdoloco.tldb;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.scores.ScoreHolder;

public final class GameplayModules {
    private GameplayModules() {}

    public static boolean enabled(ServerLevel level, String module) {
        var scoreboard = level.getServer().getScoreboard();
        var objective = scoreboard.getObjective("tldb.modules");
        if (objective == null) return true;
        var score = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly(module), objective);
        return score == null || score.value() != 0;
    }
}
