package net.hypixel.network.base.connection.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class ResponseIdentifyServerManager extends ConnResponse {
    public int identifier;
    public String ip;

    public ResponseIdentifyServerManager(Meta meta) {
        this.identifier = meta.get("identifier");
        this.ip = meta.get("ip");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("identifier", identifier);
        meta.set("ip", ip);
        return meta;
    }
}
