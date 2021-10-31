package net.hypixel.gamemanager.scoreboard.nms;

import net.minecraft.server.v1_12_R1.MinecraftServer;
import net.minecraft.server.v1_12_R1.Scoreboard;
import net.minecraft.server.v1_12_R1.ScoreboardServer;
import net.minecraft.server.v1_12_R1.ScoreboardTeam;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.scoreboard.CraftScoreboard;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public class CustomScoreboardServer_1_12 extends ScoreboardServer {

    public Set<Scoreboard> scoreboards = new HashSet<>();

    public CustomScoreboardServer_1_12() {
        super(MinecraftServer.getServer());
    }


    @Override
    public void handleTeamChanged(ScoreboardTeam scoreboardteam) {
        scoreboards.forEach((s) -> s.handleTeamChanged(scoreboardteam));
    }


    /**
     * Get rid of scoreboards in which no players on the server have it.
     */
    public void clean() {
        Set<Scoreboard> existing = new HashSet<>();
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Scoreboard sb = ((CraftScoreboard) onlinePlayer.getScoreboard()).getHandle();
            existing.add(sb);
        }

        /* Remove from the set if it isn't contained in existing */
        scoreboards.removeIf(sb -> !existing.contains(sb));
    }
}
