package net.hypixel.network.base.connection.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
public class RequestUpdateServerManager extends ConnRequest {
    public int hash;

    public RequestUpdateServerManager(JsonMeta meta) {
        this.hash = meta.get("hash");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta ret = new JsonMeta();
        ret.set("hash", this.hash);
        return ret;
    }
}
