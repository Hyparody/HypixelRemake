package net.hypixel.gamemanager.teams;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.hypixel.gamemanager.game.TeamGame;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class Team<P extends TeamPlayer, T extends TeamGame<P, ?, ?>> {
    private final T game;
    private final int maxSize;
    private final TeamColor teamColor;
    private final List<P> players = new ArrayList<>();

    /**
     * Add a player to the team
     */
    public void addPlayer(P player) {
        players.add(player);
        player.setTeam(this);
    }

    public int getSize() {
        return players.size();
    }

    public void update() {}

    @Override
    public String toString() {
        return "Team{" +
                "teamColor=" + teamColor +
                ", players=" + players +
                '}';
    }
}
