package net.hypixel.network.base.game;

import java.util.HashMap;
import java.util.Map;

public class GameTypes {
    private static Map<Integer, GameType> BY_ID = new HashMap<>();
    private static Map<String, GameType> BY_DB = new HashMap<>();

    public static final GameType BED_WARS = new GameType(0, "bed_wars", "Bed Wars");

    static void register(GameType type) {
        BY_ID.put(type.getId(), type);
        BY_DB.put(type.getDbName(), type);
    }

    public static GameType byId(int id) {
        return BY_ID.get(id);
    }

    public static GameType byDb(String dbName) {
        return BY_DB.get(dbName);
    }
}
