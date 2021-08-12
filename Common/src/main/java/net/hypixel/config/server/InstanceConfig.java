package net.hypixel.config.server;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

public class InstanceConfig extends ServerConfig {
    private GameType gameType;
    private GameMode gameMode;

    public InstanceConfig(String masterControlIp, int masterControlPort, String masterControlKey, String name, String ip, int port) {
        super(masterControlIp, masterControlPort, masterControlKey, name, ip, port);
    }

    public InstanceConfig(JsonMeta meta) {
        super(meta);

        this.gameType = meta.get("gameType");
        this.gameMode = meta.get("gameMode");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();

        meta.set("gameType", this.gameType);
        meta.set("gameMode", this.gameMode);

        return meta;
    }

    public static InstanceConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, InstanceConfig.class);
    }
}
