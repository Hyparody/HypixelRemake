package net.hypixel.gamemanager.teams;

@FunctionalInterface
public interface TeamProvider<T extends Team> {
    T createTeam(int size, TeamColor color);
}
