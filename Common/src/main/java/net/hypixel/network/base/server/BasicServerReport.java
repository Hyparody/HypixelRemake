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
    private final int numPlayers;

    public BasicServerReport(ServerType serverType, ServerInfo serverInfo, GameType gameType, GameMode gameMode, String map, int numPlayers) {
        this.serverType = serverType;
        this.serverInfo = serverInfo;
        this.gameType = gameType;
        this.gameMode = gameMode;
        this.map = map;
        this.numPlayers = numPlayers;
    }

    public BasicServerReport(ServerType serverType, ServerInfo serverInfo, GameType gameType, GameMode gameMode, String map) {
        this(serverType, serverInfo, gameType, gameMode, map, -1);
    }

    public BasicServerReport(ServerType serverType, ServerInfo serverInfo) {
        this(serverType, serverInfo, null, null, null);
    }

    public BasicServerReport(ServerType serverType, ServerInfo serverInfo, int numPlayers) {
        this(serverType, serverInfo, null, null, null, numPlayers);
    }

    public int getNumPlayers() {
        return numPlayers;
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
        meta.set("serverInfo", serverInfo.serialize());
        meta.set("numPlayers", numPlayers);
        return meta;
    }

    public static BasicServerReport deserialize(JsonMeta meta) {
        ServerType serverType = meta.get("serverType");
        ServerInfo serverInfo = ServerInfo.deserialize(meta.get("serverInfo"));
        GameType gameType = meta.get("gameType");
        GameMode gameMode = meta.get("gameMode");
        String map = meta.get("map");
        int numPlayers = meta.getOrSet("numPlayers", -1);
        return new BasicServerReport(serverType, serverInfo, gameType, gameMode, map, numPlayers);
    }
}