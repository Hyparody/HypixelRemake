package net.hypixel.network.base.connection.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class ResponseGetServer extends ConnResponse {
    public ServerInfo info;

    public ResponseGetServer(Meta meta) {
        this.info = ServerInfo.deserialize(meta);
    }

    @Override
    public Meta serialize() {
        return info.serialize();
    }
}
