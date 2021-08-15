package net.hypixel.network.base.connection.packet.balance.response;

import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponseLobbyAssignment extends ConnResponse {

    public ServerInfo serverInfo;

    public ResponseLobbyAssignment(ServerInfo serverInfo) {
        this.serverInfo = serverInfo;
    }

    public ResponseLobbyAssignment(Meta meta) {
        this.serverInfo = meta.get("info");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("info", serverInfo);
        return meta;
    }
}
