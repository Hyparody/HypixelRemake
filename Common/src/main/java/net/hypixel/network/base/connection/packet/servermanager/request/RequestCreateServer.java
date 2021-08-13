package net.hypixel.network.base.connection.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.ServerType;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class RequestCreateServer extends ConnRequest {
    public ServerType serverType;
    public GameType gameType;
    public GameMode gameMode;

    /**
     * Defaults to Proxy
     */
    public RequestCreateServer() {
        this(ServerType.PROXY, null, null);
    }

    /**
     * Defaults to lobby
     *
     * @param gameType Type
     */
    public RequestCreateServer(GameType gameType) {
        this(ServerType.LOBBY, gameType, null);
    }

    /**
     * Defaults to Mini
     *
     * @param gameType Type
     * @param gameMode Mode
     */
    public RequestCreateServer(GameType gameType, GameMode gameMode) {
        this(ServerType.MINI, gameType, gameMode);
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
}
