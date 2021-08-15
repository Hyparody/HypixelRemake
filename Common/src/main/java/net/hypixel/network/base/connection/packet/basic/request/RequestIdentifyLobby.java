package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.Meta;

public class RequestIdentifyLobby extends ConnRequest {
    public ServerInfo serverInfo;
    public GameType type;
    public ServerState serverState;

    public RequestIdentifyLobby(ServerInfo serverInfo, GameType type, ServerState serverState) {
        this.serverInfo = serverInfo;
        this.type = type;
        this.serverState = serverState;
    }

    public RequestIdentifyLobby(Meta meta) {
        this.serverInfo = meta.get("server_info");
        this.type = meta.get("type");
        this.serverState = meta.get("server_state");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("server_info", serverInfo);
        meta.set("type", type);
        meta.set("server_state", serverState);
        return meta;
    }
}
