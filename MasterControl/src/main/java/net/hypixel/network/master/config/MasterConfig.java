package net.hypixel.network.master.config;

import net.hypixel.config.server.ProxyConfig;
import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;

import java.io.File;

public abstract class MasterConfig implements JsonMetaSerializable {
    public MasterConfig(JsonMeta meta) {

    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        return meta;
    }
}
