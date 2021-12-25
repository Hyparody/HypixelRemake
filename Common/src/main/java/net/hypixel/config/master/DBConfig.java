package net.hypixel.config.master;

import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;

public class DBConfig implements JsonMetaSerializable {
    public DBType databaseType;
    public String ip;
    public int port;
    public JsonMeta auth;

    public DBConfig(DBType type) {
        this.databaseType = type;
    }

    public DBConfig(JsonMeta meta) {
        this.databaseType = DBType.valueOf(meta.get("type"));
        this.ip = meta.get("ip");
        this.port = meta.getOrSet("port", -1);
        this.auth = meta.get("auth");
    }

    public JsonMeta serialize() {
        return new JsonMeta()
                .set("type", this.databaseType.name())
                .set("ip", this.ip)
                .set("port", this.port)
                .set("auth", this.auth);
    }

    public enum DBType {MONGO, FLATFILE}
}
