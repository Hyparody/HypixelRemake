package net.hypixel.network.base.connection.packet.player.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.player.BasePlayerInfo;
import net.ultragrav.serializer.Meta;

public class ResponsePlayer extends ConnResponse {

    public BasePlayerInfo playerInfo;

    public ResponsePlayer(BasePlayerInfo info) {
        this.playerInfo = info;
    }

    public ResponsePlayer(Meta meta) {
        this.playerInfo = BasePlayerInfo.deserialize(meta);
    }

    @Override
    public Meta serialize() {
        return playerInfo.serialize();
    }
}
