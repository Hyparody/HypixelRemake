package net.hypixel.network.base.connection.packet.proxy.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponseGetPlayerServer extends ConnResponse {

    public String server;

    public ResponseGetPlayerServer(String server) {
        this.server = server;
    }

    public ResponseGetPlayerServer(Meta meta) {
        this.server = meta.get("server");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("server", server);
        return meta;
    }
}
