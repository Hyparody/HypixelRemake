package net.hypixel.network.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "get_server_response")
public class ResponseGetServer extends ConnResponse {
    public ServerInfo info;

    public ResponseGetServer(JsonMeta meta) {
        this.info = ServerInfo.deserialize(meta);
    }

    @Override
    public JsonMeta serialize() {
        return info.serialize();
    }
}
