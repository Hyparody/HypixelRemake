package net.hypixel.network.packet.goliath.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.util.Pair;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
@PacketInfo(name = "search_player_response")
public class ResponseSearchPlayer extends ConnResponse {
    private List<Pair<UUID, String>> result;

    public ResponseSearchPlayer(JsonMeta meta) {
        this.result = meta.get("result");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("result", result);
    }
}
