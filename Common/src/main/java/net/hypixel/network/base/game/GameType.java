package net.hypixel.network.base.game;

import net.hypixel.network.util.Registry;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

public class GameType implements MetaSerializable {

    public final String cleanName;
    public final Registry<String, GameMode> modeRegistry = new Registry<>();

    public GameType(String cleanName, GameMode... modes) {
        this.cleanName = cleanName;
        for (GameMode mode : modes) {
            mode.parent = this;
            modeRegistry.register(mode.dbName, mode);
        }
    }

    public int getId() {
        return GameTypes.REGISTRY.getId(this);
    }

    public String getDbName() {
        return GameTypes.REGISTRY.getIdentifier(this);
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("db_name", getDbName());
        return meta;
    }

    public static GameType deserialize(Meta meta) {
        String dbName = meta.get("db_name");
        return GameTypes.REGISTRY.get(dbName);
    }
}
