package net.hypixel.config;

import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

/**
 * Config for a Goliath (Web Control Panel) server
 */
public class GoliathConfig extends BaseConfig {
    public GoliathConfig(String masterControlIp, int masterControlPort, String masterControlKey) {
        super(masterControlIp, masterControlPort, masterControlKey);
    }

    public GoliathConfig(JsonMeta meta) {
        super(meta);
    }

    @Override
    public JsonMeta serialize() {
        return super.serialize();
    }

    public static GoliathConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, GoliathConfig.class);
    }
}
