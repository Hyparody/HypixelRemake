package net.hypixel.network.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "verify_jar")
public class RequestVerifyJar extends ConnRequest {
    public String path;
    public int hashCode;

    public RequestVerifyJar(JsonMeta meta) {
        this.path = meta.get("path");
        this.hashCode = meta.get("hashCode");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("path", path);
        meta.set("hashCode", hashCode);
        return meta;
    }
}
