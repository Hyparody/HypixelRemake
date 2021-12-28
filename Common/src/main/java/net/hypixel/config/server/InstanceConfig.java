package net.hypixel.config.server;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

/**
 * Config for an Instance, a.k.a. a "mini" server.
 */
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

        this.gameType = GameTypes.REGISTRY.get(meta.get("gameType"));
        this.gameMode = this.gameType.modeRegistry.get(meta.get("gameMode"));
        this.map = meta.get("mapName");
        this.mapSetup = meta.getOrSet("mapSetup", false);
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();

        if (this.gameType != null)
            meta.set("gameType", this.gameType.dbName);
        if (this.gameMode != null)
            meta.set("gameMode", this.gameMode.dbName);
        meta.set("mapName", this.map);
        if (mapSetup) meta.set("mapSetup", true);

        return meta;
    }

    public static InstanceConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, InstanceConfig.class);
    }
}
