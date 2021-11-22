package net.hypixel.network.base.connection.packet.balance.response;

import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

public class ResponseLobbyAssignment extends ConnResponse {

    public ServerInfo serverInfo;

    public ResponseLobbyAssignment(ServerInfo serverInfo) {
        this.serverInfo = serverInfo;
    }

    public ResponseLobbyAssignment(JsonMeta meta) {
        this.serverInfo = meta.get("info");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("info", serverInfo);
        return meta;
    }
}
