package net.hypixel.network.base.connection.packet.servermanager.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
public class ResponseVerifyJar extends ConnResponse {
    public final boolean valid;

    public ResponseVerifyJar(JsonMeta meta) {
        this.valid = meta.get("valid");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("valid", this.valid);
        return meta;
    }
}
