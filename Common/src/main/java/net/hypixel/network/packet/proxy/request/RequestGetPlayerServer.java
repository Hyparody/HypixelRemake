package net.hypixel.network.packet.proxy.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.network.packet.proxy.response.ResponseGetPlayerServer;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;
import java.util.function.Consumer;

@AllArgsConstructor
@PacketInfo(name = "player_server_get")
public class RequestGetPlayerServer extends ConnRequest {
    public UUID player;

    public RequestGetPlayerServer(JsonMeta meta) {
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        return meta;
    }
}
