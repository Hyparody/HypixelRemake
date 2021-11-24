package net.hypixel.network.packet.basic.request;

import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "identify_lobby")
public class RequestIdentifyLobby extends ConnRequest {
    public ServerInfo serverInfo;
    public GameType type;
    public ServerState serverState;
    public String map;

    public RequestIdentifyLobby(ServerInfo serverInfo, GameType type, ServerState serverState, String map) {
        this.serverInfo = serverInfo;
        this.type = type;
        this.serverState = serverState;
        this.map = map;
    }

    public RequestIdentifyLobby(JsonMeta meta) {
        this.serverInfo = meta.get("server_info");
        this.type = meta.get("type");
        this.serverState = meta.get("server_state");
        this.map = meta.get("map");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("server_info", serverInfo);
        meta.set("type", type);
        meta.set("server_state", serverState);
        meta.set("map", map);
        return meta;
    }
}
