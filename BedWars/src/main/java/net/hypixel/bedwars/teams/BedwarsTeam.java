package net.hypixel.bedwars.teams;

import lombok.Getter;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.gamemanager.teams.TeamColor;

import java.util.Map;
import java.util.HashMap;

@Getter
public class BedwarsTeam extends Team {
    private Map<TeamUpgradeType, Integer> teamUpgrades = new HashMap<>();

    public BedwarsTeam(int maxSize, TeamColor teamColor) {
        super(maxSize, teamColor);
    }
}
