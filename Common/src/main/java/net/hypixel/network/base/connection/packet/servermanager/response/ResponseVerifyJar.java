package net.hypixel.network.base.connection.packet.servermanager.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class ResponseVerifyJar extends ConnResponse {
    public final boolean valid;

    public ResponseVerifyJar(Meta meta) {
        this.valid = meta.get("valid");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("valid", this.valid);
        return meta;
    }
}
