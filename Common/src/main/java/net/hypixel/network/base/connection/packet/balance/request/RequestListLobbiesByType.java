package net.hypixel.network.base.connection.packet.balance.request;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.JsonMeta;

@NoArgsConstructor
@AllArgsConstructor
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
