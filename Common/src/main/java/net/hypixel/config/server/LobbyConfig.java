package net.hypixel.config.server;

import net.hypixel.network.base.game.GameType;
import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

public class LobbyConfig extends ServerConfig {
    private GameType gameType;

    public LobbyConfig(String masterControlIp, int masterControlPort, String masterControlKey,
                       String name, String ip, int port,
                       GameType gameType
    ) {
        super(masterControlIp, masterControlPort, masterControlKey, name, ip, port);

        this.gameType = gameType;
    }

    public LobbyConfig(JsonMeta meta) {
        super(meta);

        this.gameType = meta.get("gameType");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();

        meta.set("gameType", gameType);

        return super.serialize();
    }

    public static LobbyConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, LobbyConfig.class);
    }
}
