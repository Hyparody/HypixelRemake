package net.hypixel.gamemanager.scoreboard;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.config.server.ServerConfig;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HypixelBoardManager extends BoardManager {
    private static final DateFormat sbDateFormat = new SimpleDateFormat("MM/dd/yy");

    private ServerConfig config;

    public HypixelBoardManager(ServerConfig config, SBoard defaultBoard) {
        super(defaultBoard);
        this.config = config;
    }

    public void setScoreboardLines(SBElement... elements) {
        SBoard board = this.getDefaultBoard();
        board.clear();
        board.addElement(new SBElement("&7" + sbDateFormat.format(new Date()) + " &8" + this.config.name));
        board.addElement(new SBElement(""));
        for (SBElement element : elements) {
            board.addElement(element);
        }
        board.addElement(new SBElement(""));
        board.addElement(new SBElement("&ewww.hyparody.net"));
    }
}
