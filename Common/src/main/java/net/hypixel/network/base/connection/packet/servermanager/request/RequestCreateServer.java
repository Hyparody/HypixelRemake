package net.hypixel.network.base.connection.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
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
