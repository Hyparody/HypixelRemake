package net.hypixel.gamemanager.teams;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class TeamManager {
    private final List<Team> teams;

    public TeamManager(int teamCount) {
        teams = new ArrayList<>();
        for (int i = 0; i < teamCount; i++) {
            teams.add(new Team(TeamColor.values()[i]));
        }
    }

    public TeamManager(TeamColor... teamColors) {
        teams = new ArrayList<>();
        for (TeamColor color : teamColors) {
            teams.add(new Team(color));
        }
    }
}
