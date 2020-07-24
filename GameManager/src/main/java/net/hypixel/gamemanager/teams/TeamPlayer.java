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
        return "§" + team.getTeamColor().getColorChar() + getPlayer().getName();
    }
}
