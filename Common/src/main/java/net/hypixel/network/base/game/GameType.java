package net.hypixel.network.base.game;

import net.hypixel.network.util.Registry;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

public class GameType implements MetaSerializable {

    public final String dbName;
    public final String cleanName;
    public final Registry<String, GameMode> modeRegistry = new Registry<>();

    public GameType(String dbName, String cleanName, GameMode... modes) {
        this.dbName = dbName;
        this.cleanName = cleanName;
        for (GameMode mode : modes) {
            mode.parent = this;
            modeRegistry.register(mode.dbName, mode);
        }
    }

    public int getId() {
        return GameTypes.REGISTRY.getId(this);
    }

    public String getTypeName() {
        return GameTypes.REGISTRY.getIdentifier(this);
    }
    public String getDbName() { return dbName; }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("type_name", getTypeName());
        return meta;
    }

    public static GameType deserialize(Meta meta) {
        String dbName = meta.get("type_name");
        return GameTypes.REGISTRY.get(dbName);
    }
}
