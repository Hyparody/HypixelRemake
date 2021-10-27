package net.hypixel.gamemanager.scoreboard.nms;

import net.hypixel.gamemanager.scoreboard.CustomScoreboardTeam;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.craftbukkit.v1_12_R1.scoreboard.CraftScoreboard;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;

public class CustomScoreboardTeam_1_12 extends ScoreboardTeam implements CustomScoreboardTeam {
    private static MethodHandle sendAllMethod = null;

    static {
        try {
            Method method = ScoreboardServer.class.getDeclaredMethod("sendAll", Packet.class);
            method.setAccessible(true);
            sendAllMethod = MethodHandles.lookup().unreflect(method);
        } catch (NoSuchMethodException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    private CustomScoreboardServer_1_12 scoreboard;

    public CustomScoreboardTeam_1_12(String s) {
        this(new CustomScoreboardServer_1_12(), s);
    }

    public CustomScoreboardTeam_1_12(CustomScoreboardServer_1_12 back, String s) {
        super(back, s);
        this.scoreboard = back;
    }

    @Override
    public void addPlayer(String player) {
        this.getPlayerNameSet().add(player);
        for (Scoreboard scoreboard : scoreboard.scoreboards) {
            try {
                sendAllMethod.invoke(scoreboard, new PacketPlayOutScoreboardTeam(this, Collections.singletonList(player), 3));
            } catch (Throwable throwable) {
                throwable.printStackTrace();
            }
        }
    }

    @Override
    public void removePlayer(String player) {
        this.getPlayerNameSet().remove(player);
        for (Scoreboard scoreboard : scoreboard.scoreboards) {
            try {
                sendAllMethod.invoke(scoreboard, new PacketPlayOutScoreboardTeam(this, Collections.singletonList(player), 4));
            } catch (Throwable throwable) {
                throwable.printStackTrace();
            }
        }
    }

    @Override
    public void setPrefix(String prefix) {
        super.setPrefix(prefix);
    }

    @Override
    public void setSuffix(String suffix) {
        super.setSuffix(suffix);
    }

    @Override
    public void inject(org.bukkit.scoreboard.Scoreboard scoreboard) {
        Scoreboard nms = ((CraftScoreboard)scoreboard).getHandle();
        nms.handleTeamAdded(this);
        this.scoreboard.scoreboards.add(nms);
    }

    @Override
    public void uninject(org.bukkit.scoreboard.Scoreboard scoreboard) {
        Scoreboard nms = ((CraftScoreboard)scoreboard).getHandle();
        nms.handleTeamRemoved(this);
        this.scoreboard.scoreboards.remove(nms);
    }

    @Override
    public Collection<String> getPlayers() {
        return getPlayerNameSet();
    }
}
