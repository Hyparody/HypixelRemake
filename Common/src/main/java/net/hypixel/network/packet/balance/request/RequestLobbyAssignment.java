package net.hypixel.network.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "lobby_assignment")
public class RequestLobbyAssignment extends ConnRequest {

    public GameType gameType;

    public RequestLobbyAssignment(GameType type) {
        this.gameType = type;
    }

    public RequestLobbyAssignment(JsonMeta meta) {
        this.gameType = meta.get("game_type");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("game_type", gameType);
        return meta;
    }
}
