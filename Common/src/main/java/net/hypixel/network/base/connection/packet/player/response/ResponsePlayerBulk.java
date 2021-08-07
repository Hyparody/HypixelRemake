package net.hypixel.network.base.connection.packet.player.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.player.BasePlayerInfo;
import net.ultragrav.serializer.Meta;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ResponsePlayerBulk extends ConnResponse {
    public List<BasePlayerInfo> playerInfoList;

    public ResponsePlayerBulk(List<BasePlayerInfo> playerInfoList) {
        this.playerInfoList = playerInfoList;
    }

    public ResponsePlayerBulk(Meta meta) {
        this.playerInfoList = meta.get("list");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("list", playerInfoList);
        return meta;
    }
}
