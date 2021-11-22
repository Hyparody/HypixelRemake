package net.hypixel.network.base.connection.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
public class RequestGetJar extends ConnRequest {
    public String path;

    public RequestGetJar(JsonMeta meta) {
        this.path = meta.get("path");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("path", path);
        return meta;
    }
}
