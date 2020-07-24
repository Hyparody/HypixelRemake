package net.hypixel.gamemanager.teams;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class TeamManager<T extends Team> {
    private final TeamProvider<T> provider;
    private final List<T> teams;

    public TeamManager(TeamProvider<T> provider, int teamSize, int teamCount) {
        this.provider = provider;
        teams = new ArrayList<>();
        for (int i = 0; i < teamCount; i++) {
            teams.add(provider.createTeam(teamSize, TeamColor.values()[i]));
        }
    }

    public TeamManager(TeamProvider<T> provider, int teamSize, TeamColor... teamColors) {
        this.provider = provider;
        teams = new ArrayList<>();
        for (TeamColor color : teamColors) {
            teams.add(provider.createTeam(teamSize, color));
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
