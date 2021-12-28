package net.hypixel.config.server;

import net.hypixel.config.BaseConfig;
import net.ultragrav.serializer.JsonMeta;

/**
 * Config for any type of server.
 * Contains server name, ip, and port, and details for MasterControl.
 */
public abstract class ServerConfig extends BaseConfig {
    public final String name;
    public final String ip;
    public final int port;

    public ServerConfig(
            String masterControlIp, int masterControlPort, String masterControlKey, // BaseConfig
            String name, String ip, int port // Server Config
    ) {
        super(masterControlIp, masterControlPort, masterControlKey);

        this.name = name;
        this.ip = ip;
        this.port = port;
    }

    public ServerConfig(JsonMeta meta) {
        super(meta);

        this.name = meta.get("name");
        this.ip = meta.get("ip");
        this.port = meta.get("port");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();

        meta.set("name", name);
        meta.set("ip", ip);
        meta.set("port", port);

        return meta;
    }
}
