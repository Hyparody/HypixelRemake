package net.hypixel.network.packet.basic.response;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;


@AllArgsConstructor
@RequiredArgsConstructor
@PacketInfo(name = "response_identify_server_manager")
public class ResponseIdentifyServerManager extends ConnResponse {
    public final int identifier;
    public final String ip;

    /**
     * Whether the server is running in development or production mode (true for development)
     */
    public boolean development = false;

    public ResponseIdentifyServerManager(JsonMeta meta) {
        this.identifier = meta.get("identifier");
        this.ip = meta.get("ip");
        this.development = meta.getOrDefault("development", false);
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("identifier", identifier)
                .set("ip", ip)
                .set("development", development);
    }
}
