package net.hypixel.network.packet.player.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.player.BasePlayerInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;

@PacketInfo(name = "player_bulk_response")
public class ResponsePlayerBulk extends ConnResponse {
    public List<BasePlayerInfo> playerInfoList;

    public ResponsePlayerBulk(List<BasePlayerInfo> playerInfoList) {
        this.playerInfoList = playerInfoList;
    }

    public ResponsePlayerBulk(JsonMeta meta) {
        this.playerInfoList = meta.get("list");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("list", playerInfoList);
        return meta;
    }
}
