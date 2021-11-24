package net.hypixel.network.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;


@AllArgsConstructor
@PacketInfo(name = "response_identify_server_manager")
public class ResponseIdentifyServerManager extends ConnResponse {
    public int identifier;
    public String ip;

    public ResponseIdentifyServerManager(JsonMeta meta) {
        this.identifier = meta.get("identifier");
        this.ip = meta.get("ip");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("identifier", identifier);
        meta.set("ip", ip);
        return meta;
    }
}
