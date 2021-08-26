package net.hypixel.config.server;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

public class InstanceConfig extends ServerConfig {
    public final GameType gameType;
    public final GameMode gameMode;
    public final String map;
    public final boolean mapSetup;

    public InstanceConfig(
            String masterControlIp, int masterControlPort, String masterControlKey, // Config
            String name, String ip, int port, // ServerConfig
            GameType gameType, GameMode gameMode, // InstanceConfig
            String map) {
        super(masterControlIp, masterControlPort, masterControlKey, name, ip, port);

        this.gameType = gameType;
        this.gameMode = gameMode;
        this.map = map;
        this.mapSetup = false;
    }

    public InstanceConfig(JsonMeta meta) {
        super(meta);

        this.gameType = meta.get("gameType");
        this.gameMode = meta.get("gameMode");
        this.map = meta.get("mapName");
        this.mapSetup = meta.getOrSet("mapSetup", false);
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();

        meta.set("gameType", this.gameType);
        meta.set("gameMode", this.gameMode);
        meta.set("mapName", this.map);
        if (mapSetup) meta.set("mapSetup", true);

        return meta;
    }

    public static InstanceConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, InstanceConfig.class);
    }
}
