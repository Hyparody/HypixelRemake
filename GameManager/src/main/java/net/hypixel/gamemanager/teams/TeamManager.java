package net.hypixel.gamemanager.teams;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class TeamManager {
    private final List<Team> teams;

    public TeamManager(int teamSize, int teamCount) {
        teams = new ArrayList<>();
        for (int i = 0; i < teamCount; i++) {
            teams.add(new Team(teamSize, TeamColor.values()[i]));
        }
    }

    public TeamManager(int teamSize, TeamColor... teamColors) {
        teams = new ArrayList<>();
        for (TeamColor color : teamColors) {
            teams.add(new Team(teamSize, color));
        }
    }

    public Team getSmallestTeam() {
        Team smallest = teams.get(0);
        for (Team team : teams) {
            if (team.getSize() < smallest.getSize()) {
                smallest = team;
            }
        }
        return smallest;
    }
}
