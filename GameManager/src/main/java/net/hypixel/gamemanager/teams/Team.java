package net.hypixel.gamemanager.teams;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class Team {
    private final TeamColor teamColor;
    private List<Player> players = new ArrayList<>();

    @Override
    public String toString() {
        return "Team{" +
                "teamColor=" + teamColor +
                ", players=" + players +
                '}';
    }
}
