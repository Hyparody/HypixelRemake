package net.hypixel.config.server;

import net.hypixel.network.base.game.GameType;
import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

public class LobbyConfig extends ServerConfig {
    private GameType gameType;
    public String map;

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

        this.gameType = meta.get("gameType");
        this.map = meta.get("map");

    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();

        meta.set("gameType", gameType);
        meta.set("map", map);

        return meta;
    }

    public static LobbyConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, LobbyConfig.class);
    }
}
