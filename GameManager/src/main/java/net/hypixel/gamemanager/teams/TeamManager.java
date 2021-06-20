package net.hypixel.gamemanager.teams;

import lombok.Getter;
import net.hypixel.gamemanager.game.TeamGame;

import java.util.ArrayList;
import java.util.List;

@Getter
public class TeamManager<G extends TeamGame<?, ?>, T extends Team<G>> {
    private final TeamProvider<G, T> provider;
    private final List<T> teams;
    private final G game;

    public TeamManager(G game, TeamProvider<G, T> provider, int teamSize, int teamCount) {
        this.provider = provider;
        this.game = game;
        teams = new ArrayList<>();
        for (int i = 0; i < teamCount; i++) {
            teams.add(provider.createTeam(game, teamSize, TeamColor.values()[i]));
        }
    }

    public TeamManager(G game, TeamProvider<G, T> provider, int teamSize, TeamColor... teamColors) {
        this.provider = provider;
        this.game = game;
        teams = new ArrayList<>();
        for (TeamColor color : teamColors) {
            teams.add(provider.createTeam(game, teamSize, color));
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
