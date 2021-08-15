package net.hypixel.gamemanager.teams;

import lombok.Getter;
import net.hypixel.gamemanager.game.TeamGame;
import net.hypixel.util.tasks.Scheduler;

import java.util.ArrayList;
import java.util.List;

@Getter
public class TeamManager<G extends TeamGame<?, T, ?, ?>, T extends Team<?, G>> {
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
        Scheduler.scheduleSyncRepeatingTaskT(() -> teams.forEach(Team::update), 0, 1);
    }

    public TeamManager(G game, TeamProvider<G, T> provider, int teamSize, TeamColor... teamColors) {
        this.provider = provider;
        this.game = game;
        teams = new ArrayList<>();
        for (TeamColor color : teamColors) {
            teams.add(provider.createTeam(game, teamSize, color));
        }
    }

    public T byColor(TeamColor color) {
        for (T team : teams)
            if (team.getTeamColor() == color)
                return team;
        return null;
    }

    public T getSmallestTeam() {
        T smallest = teams.get(0);
        for (T team : teams) {
            if (team.getSize() < smallest.getSize()) {
                smallest = team;
            }
        }
        return smallest;
    }
}
