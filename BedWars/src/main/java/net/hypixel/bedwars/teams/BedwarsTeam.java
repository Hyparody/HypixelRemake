package net.hypixel.bedwars.teams;

import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.gamemanager.teams.TeamColor;
import org.bukkit.block.Bed;

import java.util.Map;
import java.util.HashMap;

@Getter
public class BedwarsTeam extends Team<Bedwars> {
    private Map<TeamUpgradeType, Integer> teamUpgrades = new HashMap<>();

    public BedwarsTeam(Bedwars bedwars, int maxSize, TeamColor teamColor) {
        super(bedwars, maxSize, teamColor);
    }
    
    public void getSpawnLocation() {
        getGame().getMapManager().getLoadedMapData().getTeamInfos().get(getTeamColor());
    }
}
