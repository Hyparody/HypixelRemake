package net.hypixel.gamemanager.teams;

import lombok.Getter;
import net.hypixel.gamemanager.game.TeamGame;
import net.hypixel.gamemanager.scoreboard.CustomScoreboardTeam;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Team<P extends TeamPlayer<T>, T extends TeamGame<P, ?, ?, ?>> {
    private final T game;
    private final int maxSize;
    private final TeamColor teamColor;
    private final List<P> players = new ArrayList<>();

    public CustomScoreboardTeam sbTeam;

    public Team(T game, int maxSize, TeamColor teamColor) {
        this.game = game;
        this.maxSize = maxSize;
        this.teamColor = teamColor;

        sbTeam = CustomScoreboardTeam.get(teamColor.name());
        sbTeam.setPrefix("" + teamColor.getChatColor() + ChatColor.BOLD + teamColor.getName().charAt(0) + " " + teamColor.getChatColor());
    }

    /**
     * Add a player to the team
     */
    public void addPlayer(P player) {
        players.add(player);
        player.setTeam(this);
        this.sbTeam.addPlayer(player.getName());
    }

    public void removePlayer(P player) {
        players.remove(player);
        if (player.getTeam() == this) player.setTeam(null);
        this.sbTeam.removePlayer(player.getName());
    }

    public int getSize() {
        return players.size();
    }

    public void update() {
    }

    @Override
    public String toString() {
        return "Team{" +
                "teamColor=" + teamColor +
                ", players=" + players +
                '}';
    }
}
