package net.hypixel.gamemanager.stats;

import net.ultragrav.serializer.Meta;

public abstract class GameStats {
    protected Meta meta = new Meta();

    protected <T> GameStat<T> create(String name, T initialValue) {
        return new GameStat<>(this, name, initialValue);
    }
}
