package net.hypixel.network.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "identify_lobby_response")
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
