package net.hypixel.config.master;

import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;

/**
 * Database config for MasterControl
 * <p>
 * In general this will always use MongoDB on production servers,
 * but it allows for flatfile in the case of testing without
 * MongoDB installed
 */
public class DBConfig implements JsonMetaSerializable {
    public DBType databaseType;
    public String ip;
    public int port;
    public JsonMeta auth;

    /**
     * Create a DBConfig, the type is the only required parameter.
     *
     * @param type Database Type
     */
    public DBConfig(DBType type) {
        this.databaseType = type;
    }

    /**
     * Deserialization constructor for use on the JSON config file
     *
     * @param meta JsonMeta representing a DBConfig
     */
    public DBConfig(JsonMeta meta) {
        this.databaseType = DBType.valueOf(meta.get("type"));
        this.ip = meta.get("ip");
        this.port = meta.getOrSet("port", -1);
        this.auth = meta.get("auth");
    }

    /**
     * Create a JSON representation of this DBConfig
     *
     * @return JsonMeta representing this DBConfig
     */
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("type", this.databaseType.name())
                .set("ip", this.ip)
                .set("port", this.port)
                .set("auth", this.auth);
    }

    /**
     * Database Type, currently:
     * - MongoDB (MONGO)
     * - Flat file (FLATFILE) (development only)
     */
    public enum DBType {MONGO, FLATFILE}
}
