package net.hypixel.network.base.game;

import net.hypixel.network.util.Registry;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

public class GameType implements JsonMetaSerializable {
    public final String dbName;
    public final String cleanName;

    public final Registry<String, GameMode> modeRegistry = new Registry<>();

    public GameType(String dbName, String cleanName, GameMode... modes) {
        this.dbName = dbName;
        this.cleanName = cleanName;
        for (GameMode mode : modes) {
            mode.parent = this;
            modeRegistry.register(mode.dbName, mode);
            GameModes.REGISTRY.register(mode.dbName, mode);
        }
    }

    public int getId() {
        return GameTypes.REGISTRY.getId(this);
    }

    public String getTypeName() {
        return GameTypes.REGISTRY.getIdentifier(this);
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("type_name", getTypeName());
        return meta;
    }

    public static GameType deserialize(JsonMeta meta) {
        return GameTypes.REGISTRY.get(meta.get("type_name"));
    }

    @Override
    public String toString() {
        return cleanName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || o.getClass() != getClass()) return false;

        return ((GameType) o).dbName.equals(dbName);
    }
}
