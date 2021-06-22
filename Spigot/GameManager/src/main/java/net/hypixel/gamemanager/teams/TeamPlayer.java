package net.hypixel.gamemanager.teams;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.HypixelPlayer;
import org.bukkit.entity.Player;

@Getter
@Setter
public abstract class TeamPlayer extends HypixelPlayer {
    private Team team;

    public TeamPlayer(Player player) {
        super(player);
    }

    public String getDisplayName() {
        String name = getPlayer().getName();
        if (team != null) {
            name = "§" + team.getTeamColor().getColorChar() + name;
        }
        return name;
    }
}
