package net.hypixel.network.packet.database.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "player_data_get_response")
public class ResponsePlayerData extends ConnResponse {
    public JsonMeta data;

    public ResponsePlayerData(JsonMeta data) {
        this.data = data;
    }

    @Override
    public JsonMeta serialize() {
        return data;
    }
}
