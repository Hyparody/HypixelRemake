package net.hypixel.gamemanager;

import net.hypixel.config.server.ServerConfig;

public interface BaseServer<T extends GamePlayer> {
    GamePlayerManager<T> getPlayerManager();
    ServerConfig config();
}
