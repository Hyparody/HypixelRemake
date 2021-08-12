package net.hypixel.network.base.connection.packet.servermanager.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class ResponseGetJar extends ConnResponse {
    public final byte[] data;

    public ResponseGetJar(Meta meta) {
        this.data = meta.get("data");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("data", this.data);
        return meta;
    }
}
