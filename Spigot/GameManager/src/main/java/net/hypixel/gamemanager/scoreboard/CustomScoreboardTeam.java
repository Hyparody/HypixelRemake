package net.hypixel.gamemanager.scoreboard;

import net.hypixel.gamemanager.scoreboard.nms.CustomScoreboardTeam_1_12;
import org.bukkit.scoreboard.Scoreboard;

import java.util.Collection;

public interface CustomScoreboardTeam {
    void addPlayer(String player);
    void removePlayer(String player);

    void setPrefix(String prefix);
    void setSuffix(String suffix);

    String getPrefix();
    String getSuffix();

    void inject(Scoreboard scoreboard);
    void uninject(Scoreboard scoreboard);

    Collection<String> getPlayers();

    static CustomScoreboardTeam get(String name) {
        return new CustomScoreboardTeam_1_12(name);
    }
}
