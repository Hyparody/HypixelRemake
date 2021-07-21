package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseGetPlayerServer;
import net.ultragrav.serializer.Meta;

import java.util.UUID;
import java.util.function.Consumer;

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

    public RequestGetPlayerServer(Meta meta) {
        this.player = meta.get("player");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        return meta;
    }
}
