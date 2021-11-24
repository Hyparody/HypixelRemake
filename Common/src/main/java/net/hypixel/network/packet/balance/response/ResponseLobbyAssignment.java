package net.hypixel.network.packet.balance.response;

import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "lobby_assignment_response")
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
