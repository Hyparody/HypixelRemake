package net.hypixel.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
public abstract class BaseConfig {
    public final String name;
    public final String ip;
    public final int port;

    public final String masterControlIp;
    public final int masterControlPort;
    public final String masterControlKey;

    public BaseConfig(JsonMeta meta) {
        this.name = meta.get("name");
        this.ip = meta.get("ip");
        this.port = meta.get("port");

        this.masterControlIp = meta.get("mastercontrol.ip");
        this.masterControlPort = meta.get("mastercontrol.port");
        this.masterControlKey = meta.get("mastercontrol.key");
    }

    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("name", name);
        meta.set("ip", ip);
        meta.set("port", port);

        meta.set("mastercontrol.ip", masterControlIp);
        meta.set("mastercontrol.port", masterControlPort);
        meta.set("mastercontrol.key", masterControlKey);
        return meta;
    }
}
