package net.hypixel.network.packet.balance.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "assign_join_server_response")
public class ResponseAssignJoinServer extends ConnResponse {
    private final ServerInfo serverInfo;

    public ResponseAssignJoinServer(ServerInfo serverInfo) {
        this.serverInfo = serverInfo;
    }

    public ResponseAssignJoinServer(JsonMeta meta) {
        this.serverInfo = meta.get("server_info");
    }

    public ServerInfo getServerInfo() {
        return serverInfo;
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta().set("server_info", serverInfo);
    }
}
