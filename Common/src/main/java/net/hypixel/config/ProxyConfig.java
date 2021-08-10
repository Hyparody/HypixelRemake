package net.hypixel.config;

import net.ultragrav.serializer.JsonMeta;

public class ProxyConfig extends BaseConfig {
    public ProxyConfig(String name, String ip, int port, String masterControlIp, int masterControlPort, String masterControlKey) {
        super(name, ip, port, masterControlIp, masterControlPort, masterControlKey);
    }

    public ProxyConfig(JsonMeta meta) {
        super(meta);
    }

    @Override
    public JsonMeta serialize() {
        return super.serialize();
    }
}
