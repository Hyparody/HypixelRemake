package net.hypixel.gamemanager.teams;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class Team {
    private final int maxSize;
    private final TeamColor teamColor;
    private final List<TeamPlayer> players = new ArrayList<>();

    public void addPlayer(TeamPlayer player) {
        players.add(player);
        player.setTeam(this);
    }

    public int getSize() {
        return players.size();
    }

    @Override
    public String toString() {
        return "Team{" +
                "teamColor=" + teamColor +
                ", players=" + players +
                '}';
    }
}
