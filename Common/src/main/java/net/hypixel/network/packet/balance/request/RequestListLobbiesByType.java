package net.hypixel.network.packet.balance.request;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@NoArgsConstructor
@AllArgsConstructor
@PacketInfo(name = "list_lobbies_type")
public class RequestListLobbiesByType extends ConnRequest {
    public GameType gameType;

    public RequestListLobbiesByType(JsonMeta meta) {
        this.gameType = meta.getOrSet("gameType", this.gameType);
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta ret = new JsonMeta();
        ret.set("gameType", this.gameType);
        return ret;
    }
}
