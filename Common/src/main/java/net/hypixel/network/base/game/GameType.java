package net.hypixel.network.base.game;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

@Getter
@AllArgsConstructor
public class GameType implements MetaSerializable {
    private int id;
    private String dbName;
    private String cleanName;

    public GameType(Meta meta) {
        this.id = meta.get("id");
        this.dbName = meta.get("db_name");
        this.cleanName = meta.get("clean_name");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("id", id);
        meta.set("db_name", dbName);
        meta.set("clean_name", cleanName);
        return meta;
    }
}
