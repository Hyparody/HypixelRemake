package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.ultragrav.serializer.JsonMeta;

/**
 * Shut down the entire network including MasterControl
 */
public class RequestFullShutdown extends ConnRequest {
    public RequestFullShutdown(JsonMeta meta) {
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
