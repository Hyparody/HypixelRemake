package net.hypixel.network.base.connection.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
public class ResponseIdentifyServerManager extends ConnResponse {
    public int identifier;
    public String ip;

    public ResponseIdentifyServerManager(JsonMeta meta) {
        this.identifier = meta.get("identifier");
        this.ip = meta.get("ip");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("identifier", identifier);
        meta.set("ip", ip);
        return meta;
    }
}
