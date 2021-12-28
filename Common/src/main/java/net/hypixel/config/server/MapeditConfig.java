package net.hypixel.config.server;

import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

/**
 * Config for a MapEdit instance
 */
public class MapeditConfig extends ServerConfig {
    public final String map;

    public MapeditConfig(
            String masterControlIp, int masterControlPort, String masterControlKey, // Config
            String name, String ip, int port, // InstanceConfig
            String map) {
        super(masterControlIp, masterControlPort, masterControlKey, name, ip, port);

        this.map = map;
    }

    public MapeditConfig(JsonMeta meta) {
        super(meta);

        this.map = meta.get("mapName");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();
        meta.set("mapName", this.map);
        return meta;
    }

    public static MapeditConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, MapeditConfig.class);
    }
}
