package net.hypixel.network.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "player_login")
public class RequestPlayerLogin extends ConnRequest {
    public UUID id;
    public String name;

    public RequestPlayerLogin(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public RequestPlayerLogin(JsonMeta meta) {
        this.id = meta.get("id");
        this.name = meta.get("name");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("id", id);
        meta.set("name", name);
        return meta;
    }
}
