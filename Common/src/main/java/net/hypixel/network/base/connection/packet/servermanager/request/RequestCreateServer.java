package net.hypixel.network.base.connection.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class RequestCreateServer extends ConnRequest {
    public ServerCreationSettings settings;

    public RequestCreateServer(Meta meta) {
        settings = ServerCreationSettings.deserialize(meta);
    }

    @Override
    public Meta serialize() {
        return settings.serialize();
    }
}
