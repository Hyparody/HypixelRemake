package net.hypixel.network.base.connection.packet.servermanager.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class ResponseCreateServer extends ConnResponse {
    public final boolean success;
    public final int serverCount;
    public final ServerInfo info;

    public ResponseCreateServer(Meta meta) {
        this.success = meta.get("success");
        this.serverCount = meta.get("serverCount");
        this.info = meta.get("info");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("success", this.success);
        meta.set("serverCount", this.serverCount);
        meta.set("info", this.info);
        return meta;
    }
}
