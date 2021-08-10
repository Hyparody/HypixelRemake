package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.Meta;

public class RequestLobbyAssignment extends ConnRequest {

    public GameType gameType;

    public RequestLobbyAssignment(GameType type) {
        this.gameType = type;
    }

    public RequestLobbyAssignment(Meta meta) {
        this.gameType = meta.get("game_type");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("game_type", gameType);
        return meta;
    }
}
