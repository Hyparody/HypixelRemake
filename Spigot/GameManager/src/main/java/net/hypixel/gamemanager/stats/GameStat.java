package net.hypixel.gamemanager.stats;

public class GameStat<T> {
    private GameStats parent;
    private String name;
    private T defaultValue;

    protected GameStat(GameStats parent, String name, T defaultValue) {
        this.parent = parent;
        this.name = name;
        this.defaultValue = defaultValue;
    }

    public void set(T value) {
        parent.meta.set(name, value);
    }

    public T get() {
        return parent.meta.getOrSet(name, defaultValue);
    }
}
