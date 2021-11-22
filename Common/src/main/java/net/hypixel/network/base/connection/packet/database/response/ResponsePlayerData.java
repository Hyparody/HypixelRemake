package net.hypixel.network.base.connection.packet.database.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMeta;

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
