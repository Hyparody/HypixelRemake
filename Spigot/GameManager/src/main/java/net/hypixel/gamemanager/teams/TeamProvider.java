package net.hypixel.gamemanager.teams;

import net.hypixel.gamemanager.game.TeamGame;

@FunctionalInterface
public interface TeamProvider<G extends TeamGame<?, T, ?, ?>, T extends Team<?, G>> {
    T createTeam(G game, int size, TeamColor color);
}
