package net.hypixel.network.base.connection.packet.balance.request;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.Meta;

@NoArgsConstructor
@AllArgsConstructor
public class RequestListLobbiesByType extends ConnRequest {
    public GameType gameType;

    public RequestListLobbiesByType(Meta meta) {
        this.gameType = meta.getOrSet("gameType", this.gameType);
    }

    @Override
    public Meta serialize() {
        Meta ret = new Meta();
        ret.set("gameType", this.gameType);
        return ret;
    }
}
