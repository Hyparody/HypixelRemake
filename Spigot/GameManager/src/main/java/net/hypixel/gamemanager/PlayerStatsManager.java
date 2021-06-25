package net.hypixel.gamemanager;

import com.google.common.cache.LoadingCache;
import com.sun.javafx.scene.control.GlobalMenuAdapter;
import net.ultragrav.serializer.Meta;

import java.util.HashMap;
import java.util.Map;

public class PlayerStatsManager {
    private class LoadedStats {
        private String game;
        private long lastAccess;
        private Meta data;
    }

    private HypixelPlayer parent;

    private Map<String, LoadedStats> loadedStats = new HashMap<>();

    public PlayerStatsManager(HypixelPlayer parent) {
        this.parent = parent;
    }

    void update() {
        loadedStats.entrySet().removeIf(el -> System.currentTimeMillis() - el.getValue().lastAccess > 30);
    }

    public Meta getStats(String game) {
        if (loadedStats.containsKey(game)) {
            LoadedStats ld = loadedStats.get(game);
            ld.lastAccess = System.currentTimeMillis();
            return ld.data;
        }
        // TODO: Load stats from database
        LoadedStats ld = new LoadedStats();
        ld.game = game;
        ld.lastAccess = System.currentTimeMillis();
        ld.data = new Meta();
        loadedStats.put(game, ld);
        return ld.data;
    }
}
