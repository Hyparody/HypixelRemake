package net.hypixel.network.packet.servermanager.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "verify_jar_response")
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
