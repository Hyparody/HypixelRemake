package net.hypixel.network.base.connection.packet.servermanager.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
public class ResponseUpdateServerManager extends ConnResponse {
    public boolean update;
    public final byte[] data;

    public ResponseUpdateServerManager(JsonMeta meta) {
        this.update = meta.get("update");
        this.data = meta.getOrSet("data", null);
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("update", this.update);
        if (this.data != null)
            meta.set("data", this.data);
        return meta;
    }
}
