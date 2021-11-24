package net.hypixel.network.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "update_server_manager")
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
