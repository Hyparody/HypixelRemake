package net.hypixel.network.packet.player.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.player.BasePlayerInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "player_response")
public class ResponsePlayer extends ConnResponse {
    public BasePlayerInfo playerInfo;

    public ResponsePlayer(BasePlayerInfo info) {
        this.playerInfo = info;
    }

    public ResponsePlayer(JsonMeta meta) {
        this.playerInfo = BasePlayerInfo.deserialize(meta);
    }

    @Override
    public JsonMeta serialize() {
        return playerInfo.serialize();
    }
}
