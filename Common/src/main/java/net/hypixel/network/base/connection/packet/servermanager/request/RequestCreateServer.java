package net.hypixel.network.base.connection.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.ServerType;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.Meta;

import java.sql.PreparedStatement;

@AllArgsConstructor
public class RequestCreateServer extends ConnRequest {
    public GameType gameType;
    public GameMode gameMode;

    public RequestCreateServer() {
        this(null, null);
    }

    public RequestCreateServer(GameType gameType) {
        this(gameType, null);
    }

    public RequestCreateServer(Meta meta) {
        this.gameType = meta.get("gameType");
        this.gameMode = meta.get("gameMode");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();

        if (gameType != null) meta.set("gameType", null);
        if (gameMode != null) meta.set("gameMode", null);

        return meta;
    }

    public ServerType getServerType() {
        if (gameType == null) return ServerType.PROXY;
        if (gameMode == null) return ServerType.LOBBY;
        return ServerType.MINI;
    }
}
