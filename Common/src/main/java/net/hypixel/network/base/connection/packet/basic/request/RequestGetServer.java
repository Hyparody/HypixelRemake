package net.hypixel.network.base.connection.packet.basic.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
public class RequestGetServer extends ConnRequest {
    public String name;

    public RequestGetServer(JsonMeta meta) {
        this.name = meta.get("name");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("name", name);
        return meta;
    }
}
