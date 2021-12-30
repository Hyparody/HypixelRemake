package net.hypixel.network.packet.goliath.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@Getter
@AllArgsConstructor
@PacketInfo(name = "search_player")
public class RequestSearchPlayer extends ConnRequest {
    private final String search;

    public RequestSearchPlayer(JsonMeta meta) {
        this.search = meta.get("search");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("search", search);
    }
}
