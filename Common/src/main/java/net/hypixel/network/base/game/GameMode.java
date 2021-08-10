package net.hypixel.network.base.game;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

@RequiredArgsConstructor
public class GameMode implements MetaSerializable {
    public GameType parent;
    public final String dbName;
    public final String cleanName;

    public static GameMode deserialize(Meta meta) {
        GameType type = GameTypes.REGISTRY.get(meta.get("game_type"));
        if(type == null) return null;
        return type.modeRegistry.get(meta.get("game_mode"));
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("game_type", parent.getTypeName());
        meta.set("game_mode", dbName);
        return meta;
    }
}
