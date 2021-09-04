package net.hypixel.network.base.game;

import lombok.RequiredArgsConstructor;
import net.ultragrav.serializer.*;

@RequiredArgsConstructor
public class GameMode implements MetaSerializable {
    public GameType parent;
    public final String dbName;
    public final String cleanName;
    public int maxPartySize = -1;

    public GameMode maxPartySize(int maxPartySize) {
        this.maxPartySize = maxPartySize;
        return this;
    }

    public static GameMode deserialize(Meta meta) {
        GameType type = GameType.deserialize(meta.getMeta("game_type"));
        if (type == null) return null;
        return type.modeRegistry.get(meta.get("game_mode"));
    }

    public static GameMode deserialize(JsonMeta meta) {
        return deserialize(meta.toMeta());
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("game_type", parent.serialize());
        meta.set("game_mode", dbName);
        return meta;
    }

    @Override
    public String toString() {
        return cleanName;
    }
}
