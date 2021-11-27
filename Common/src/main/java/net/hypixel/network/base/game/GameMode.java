package net.hypixel.network.base.game;

import lombok.RequiredArgsConstructor;
import net.ultragrav.serializer.*;

@RequiredArgsConstructor
public class GameMode implements JsonMetaSerializable {
    public GameType parent;
    public final String dbName;
    public final String cleanName;
    public int maxPartySize = -1;

    public GameMode maxPartySize(int maxPartySize) {
        this.maxPartySize = maxPartySize;
        return this;
    }

    public static GameMode deserialize(JsonMeta meta) {
        GameType type = meta.get("game_type");
        if (type == null) return null;
        return type.modeRegistry.get(meta.get("game_mode"));
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("game_type", parent);
        meta.set("game_mode", dbName);
        return meta;
    }

    @Override
    public String toString() {
        return cleanName;
    }
}
