package net.hypixel.gamemanager.scoreboard;

import net.hypixel.util.collections.pairs.Pair;

import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class CustomTeamManager {
    private static Map<Pair<String, String>, CustomScoreboardTeam> byPrefix = new HashMap<>();
    private static Map<String, CustomScoreboardTeam> byPlayer = new HashMap<>();

    private CustomTeamManager() {}

    public static void set(String player, String prefix, String suffix) {
        Pair<String, String> pair = new Pair<>(prefix, suffix);
        CustomScoreboardTeam team = byPrefix.get(pair);
        if (team == null) {
            team = CustomScoreboardTeam.get(Integer.toHexString(ThreadLocalRandom.current().nextInt(Integer.MAX_VALUE)));
            byPrefix.put(pair, team);
        }

        CustomScoreboardTeam old = byPlayer.get(player);
        old.removePlayer(player);
        if (old.getPlayers().isEmpty()) {

        }

        // TODO: Finish this
    }
}
