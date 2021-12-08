package net.hypixel.gamemanager.teams;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.game.TeamGame;
import org.bukkit.entity.Player;

@Getter
@Setter
public abstract class TeamPlayer<T extends TeamGame<?, ?, ?, ?>> extends GamePlayer {
    private Team<?, T> team;

    public TeamPlayer(Player player) {
        super(player);
    }

    public void rejoin() {
        if (team != null)
            team.rejoinPlayer(this);
    }

    public String getDisplayName() {
        String name = getPlayer().getName();
        if (team != null) {
            name = "§" + team.getTeamColor().getColorChar() + name;
        }
        return name;
    }
}
