package net.hypixel.gamemanager.scoreboard.nms;

import net.minecraft.server.v1_12_R1.MinecraftServer;
import net.minecraft.server.v1_12_R1.Scoreboard;
import net.minecraft.server.v1_12_R1.ScoreboardServer;
import net.minecraft.server.v1_12_R1.ScoreboardTeam;

import java.util.ArrayList;
import java.util.List;

public class CustomScoreboardServer_1_12 extends ScoreboardServer {

    public List<Scoreboard> scoreboards = new ArrayList<>();

    public CustomScoreboardServer_1_12() {
        super(MinecraftServer.getServer());
    }


    @Override
    public void handleTeamChanged(ScoreboardTeam scoreboardteam) {
        scoreboards.forEach((s) -> s.handleTeamChanged(scoreboardteam));
    }
}
