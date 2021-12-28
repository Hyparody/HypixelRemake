package net.hypixel.config.server;

import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

/**
 * Config for a Lobby
 */
public class LobbyConfig extends ServerConfig {
    public GameType gameType;
    public String map;
    public boolean mapSetup = false;

    public LobbyConfig(
            String masterControlIp, int masterControlPort, String masterControlKey, // BaseConfig
            String name, String ip, int port, // ServerConfig
            GameType gameType, String map // LobbyConfig
    ) {
        super(masterControlIp, masterControlPort, masterControlKey, name, ip, port);

        this.gameType = gameType;
        this.map = map;
    }

    public LobbyConfig(JsonMeta meta) {
        super(meta);

        if (meta.has("gameType"))
            this.gameType = GameTypes.REGISTRY.get(meta.get("gameType"));
        this.map = meta.get("map");
        this.mapSetup = meta.getOrSet("mapSetup", false);
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();

        if (this.gameType != null)
            meta.set("gameType", gameType.dbName);
        meta.set("map", map);
        if (mapSetup) meta.set("mapSetup", true);

        return meta;
    }

    public static LobbyConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, LobbyConfig.class);
    }
}
