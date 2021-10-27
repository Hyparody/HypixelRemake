package net.hypixel.gamemanager.scoreboard;

import net.hypixel.StaticConfig;
import net.hypixel.config.server.ServerConfig;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class HypixelBoardManager extends BoardManager {
    private static final DateFormat sbDateFormat = new SimpleDateFormat("MM/dd/yy");

    private String name;
    private SBElement titleElement;
    private ServerConfig config;

    public HypixelBoardManager(ServerConfig config, String name) {
        super(new SBoard("main", new SBElement(name)));
        this.name = name;
        this.titleElement = getDefaultBoard().getTitle();
        this.titleElement.setTextGetter(() -> {
            if (frame < 20) return "&e&l" + name;
            else if (frame < 20 + name.length()) {
                return "&f&l" + name.substring(0, frame - 20) + "&6&l" + name.charAt(frame - 20) + "&e&l" + name.substring(frame - 19);
            } else if (frame < 20 + name.length() + 8) {
                return "&f&l" + name;
            } else if (frame < 20 + name.length() + 14) {
                return "&" + ((frame % 6) < 3 ? 'e' : 'f') + "&l" + name;
            }
            return null;
        });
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
        board.addElement(new SBElement("&e" + StaticConfig.serverWebsite));
    }

    int frame = 0;

    @Override
    public void update() {
        frame++;

        if (frame >= 20 + name.length() + 14)
            frame = 0;

        super.update();
    }
}
