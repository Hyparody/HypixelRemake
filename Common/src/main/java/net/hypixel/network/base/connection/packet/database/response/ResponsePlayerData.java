package net.hypixel.network.base.connection.packet.database.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.Meta;

public class ResponsePlayerData extends ConnResponse {

    public JsonMeta data;

    public ResponsePlayerData(JsonMeta data) {
        this.data = data;
    }

    public ResponsePlayerData(Meta meta) {
        data = meta.get("data");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("data", data);
        return meta;
    }
}
