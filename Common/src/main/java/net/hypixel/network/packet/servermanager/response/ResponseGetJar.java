package net.hypixel.network.packet.servermanager.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "get_jar_response")
public class ResponseGetJar extends ConnResponse {
    public final byte[] data;

    public ResponseGetJar(JsonMeta meta) {
        this.data = meta.get("data");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("data", this.data);
        return meta;
    }
}
