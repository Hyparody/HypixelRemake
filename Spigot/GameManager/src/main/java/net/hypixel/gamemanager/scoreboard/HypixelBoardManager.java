package net.hypixel.gamemanager.scoreboard;

import net.hypixel.StaticConfig;
import net.hypixel.config.server.ServerConfig;
import net.hypixel.gamemanager.BaseServer;
import net.hypixel.gamemanager.GamePlayer;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class HypixelBoardManager<T extends GamePlayer> extends BoardManager<T> {
    private static final DateFormat sbDateFormat = new SimpleDateFormat("MM/dd/yy");

    private final String name;
    private final ServerConfig config;

    public HypixelBoardManager(BaseServer<T> server, String name) {
        super(server, new SBoard<>("main", new SBElement<>(name)));
        this.name = name;
        SBElement<T> titleElement = getDefaultBoard().getTitle();
        titleElement.setTextGetter(() -> {
            if (frame < 40) return "&e&l" + name;
            else if (frame < 40 + name.length()) {
                return "&f&l" + name.substring(0, frame - 40) + "&6&l" + name.charAt(frame - 40) + "&e&l" + name.substring(frame - 39);
            } else if (frame < 40 + name.length() + 8) {
                return "&f&l" + name;
            } else if (frame < 40 + name.length() + 14) {
                return "&" + ((frame % 6) < 3 ? 'e' : 'f') + "&l" + name;
            }
            return null;
        });
        this.config = server.config();
    }

    @SafeVarargs
    public final void setScoreboardLines(SBElement<T>... elements) {
        SBoard<T> board = this.getDefaultBoard();
        board.clear();
        board.addElement(new SBElement<>("&7" + sbDateFormat.format(new Date()) + " &8" + this.config.name));
        board.addElement(new SBElement<>(""));
        for (SBElement<T> element : elements) {
            board.addElement(element);
        }
        board.addElement(new SBElement<>(""));
        board.addElement(new SBElement<>("&e" + StaticConfig.serverWebsite));
    }

    int frame = 0;

    @Override
    public void update() {
        frame++;

        if (frame >= 40 + name.length() + 14)
            frame = 0;

        super.update();
    }
}
