package net.hypixel.network.base.connection.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
public class ResponseIdentifyLobby extends ConnResponse {
    public int id;

    public ResponseIdentifyLobby(JsonMeta meta) {
        this.id = meta.get("id");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("id", id);
        return meta;
    }
}
