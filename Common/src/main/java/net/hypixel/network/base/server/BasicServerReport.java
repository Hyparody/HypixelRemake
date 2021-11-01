package net.hypixel.network.base.server;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;

public class BasicServerReport implements JsonMetaSerializable {
    private final ServerType serverType;
    private final ServerInfo serverInfo;
    private final GameType gameType;
    private final GameMode gameMode;
    private final String map;

    public BasicServerReport(ServerType serverType, ServerInfo serverInfo, GameType gameType, GameMode gameMode, String map) {
        this.serverType = serverType;
        this.serverInfo = serverInfo;
        this.gameType = gameType;
        this.gameMode = gameMode;
        this.map = map;
    }
    public ServerType getServerType() {
        return serverType;
    }

    public ServerInfo getServerInfo() {
        return serverInfo;
    }

    public GameType getGameType() {
        return gameType;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public String getMap() {
        return map;
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("serverType", serverType);
        if (gameType != null) meta.set("gameType", gameType);
        if (gameMode != null) meta.set("gameMode", gameMode);
        if (map != null) meta.set("map", map);
        meta.set("serverInfo", serverInfo.serialize().toJsonMeta());
        return meta;
    }

    public static BasicServerReport deserialize(JsonMeta meta) {
        ServerType serverType = meta.get("serverType");
        ServerInfo serverInfo = ServerInfo.deserialize(meta.getAsJsonMeta("serverInfo").toMeta());
        GameType gameType = meta.get("gameType");
        GameMode gameMode = meta.get("gameMode");
        String map = meta.get("map");
        return new BasicServerReport(serverType, serverInfo, gameType, gameMode, map);
    }
}