package net.hypixel.network.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "create_server")
public class RequestCreateServer extends ConnRequest {
    public ServerCreationSettings settings;

    public RequestCreateServer(JsonMeta meta) {
        settings = ServerCreationSettings.deserialize(meta);
    }

    @Override
    public JsonMeta serialize() {
        return settings.serialize();
    }
}
