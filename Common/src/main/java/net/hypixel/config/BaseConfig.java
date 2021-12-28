package net.hypixel.config;

import lombok.AllArgsConstructor;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;

/**
 * Basic config for anything that requires a
 * MasterControl connection.
 */
@AllArgsConstructor
public abstract class BaseConfig implements JsonMetaSerializable {
    public final String masterControlIp;
    public final int masterControlPort;
    public final String masterControlKey;

    public BaseConfig(JsonMeta meta) {
        this.masterControlIp = meta.get("mastercontrol.ip");
        this.masterControlPort = meta.get("mastercontrol.port");
        this.masterControlKey = meta.get("mastercontrol.key");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();

        meta.set("mastercontrol.ip", masterControlIp);
        meta.set("mastercontrol.port", masterControlPort);
        meta.set("mastercontrol.key", masterControlKey);

        return meta;
    }
}
