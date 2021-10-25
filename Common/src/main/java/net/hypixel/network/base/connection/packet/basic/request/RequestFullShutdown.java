package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.ultragrav.serializer.Meta;

/**
 * Shut down the entire network including MasterControl
 */
public class RequestFullShutdown extends ConnRequest {
    public RequestFullShutdown(Meta meta) {
    }

    @Override
    public Meta serialize() {
        return new Meta();
    }
}
