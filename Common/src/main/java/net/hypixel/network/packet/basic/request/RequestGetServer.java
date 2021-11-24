package net.hypixel.network.packet.basic.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "get_server")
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
