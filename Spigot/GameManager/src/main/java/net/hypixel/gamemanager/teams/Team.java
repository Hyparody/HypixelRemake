package net.hypixel.gamemanager.teams;

import lombok.Getter;
import net.hypixel.gamemanager.game.TeamGame;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Team<P extends TeamPlayer, T extends TeamGame<P, ?, ?>> {
    private final T game;
    private final int maxSize;
    private final TeamColor teamColor;
    private final List<P> players = new ArrayList<>();

    private org.bukkit.scoreboard.Team sbTeam;

    public Team(T game, int maxSize, TeamColor teamColor) {
        this.game = game;
        this.maxSize = maxSize;
        this.teamColor = teamColor;

        if ((this.sbTeam = Bukkit.getScoreboardManager().getMainScoreboard().getTeam(teamColor.name())) == null) {
            this.sbTeam = Bukkit.getScoreboardManager().getMainScoreboard().registerNewTeam(teamColor.name());
        }
        this.sbTeam.setPrefix("" + teamColor.getChatColor() + ChatColor.BOLD + teamColor.getName().substring(0, 1) + " " + teamColor.getChatColor());
    }

    /**
     * Add a player to the team
     */
    public void addPlayer(P player) {
        players.add(player);
        player.setTeam(this);
        this.sbTeam.addEntry(player.getName());
    }

    public void removePlater(P player) {
        players.remove(player);
        if (player.getTeam() == this) player.setTeam(null);
        this.sbTeam.removeEntry(player.getName());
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
