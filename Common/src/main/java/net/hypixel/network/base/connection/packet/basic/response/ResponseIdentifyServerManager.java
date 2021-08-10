package net.hypixel.network.base.connection.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class ResponseIdentifyServerManager extends ConnResponse {
    public int identifier;

    public ResponseIdentifyServerManager(Meta meta) {
        this.identifier = meta.get("identifier");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("identifier", identifier);
        return meta;
    }
}
