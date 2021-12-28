package net.hypixel.config.server;

import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

/**
 * Config for a proxy
 */
public class ProxyConfig extends ServerConfig {
    public ProxyConfig(String masterControlIp, int masterControlPort, String masterControlKey, String name, String ip, int port) {
        super(masterControlIp, masterControlPort, masterControlKey, name, ip, port);
    }

    public ProxyConfig(JsonMeta meta) {
        super(meta);
    }

    @Override
    public JsonMeta serialize() {
        return super.serialize();
    }

    public static ProxyConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, ProxyConfig.class);
    }
}
