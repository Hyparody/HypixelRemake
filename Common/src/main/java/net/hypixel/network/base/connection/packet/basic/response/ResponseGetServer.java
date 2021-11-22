package net.hypixel.network.base.connection.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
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
