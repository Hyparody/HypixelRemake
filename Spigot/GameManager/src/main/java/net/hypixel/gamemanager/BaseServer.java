package net.hypixel.gamemanager;

public interface BaseServer<T extends GamePlayer> {
    GamePlayerManager<T> getPlayerManager();
}
