package net.hypixel.network.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.network.packet.proxy.response.ResponseGetPlayerServer;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;
import java.util.function.Consumer;

@PacketInfo(name = "player_server_get")
public class RequestGetPlayerServer extends ConnRequest {

    public UUID player;

    /**
     * Instance -> MasterControl
     * MasterControl -> Proxy
     * @param player
     * @param serverConsumer
     */
    public RequestGetPlayerServer(UUID player, Consumer<String> serverConsumer) {
        this.player = player;
        this.callback = (r) -> {
            if(r instanceof ResponseGetPlayerServer) {
                serverConsumer.accept(((ResponseGetPlayerServer) r).server);
            }
        };
    }

    public RequestGetPlayerServer(JsonMeta meta) {
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        return meta;
    }
}
