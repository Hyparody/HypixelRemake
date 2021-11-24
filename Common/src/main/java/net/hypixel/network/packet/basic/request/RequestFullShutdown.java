package net.hypixel.network.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

/**
 * Shut down the entire network including MasterControl
 */
@PacketInfo(name = "full_shutdown")
public class RequestFullShutdown extends ConnRequest {
    public RequestFullShutdown(JsonMeta meta) {
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
