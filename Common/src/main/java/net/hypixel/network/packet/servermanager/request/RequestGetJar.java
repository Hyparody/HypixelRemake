package net.hypixel.network.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "get_jar")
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
