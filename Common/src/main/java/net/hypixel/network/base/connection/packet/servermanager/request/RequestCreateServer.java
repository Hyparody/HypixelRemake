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
    public String apiKey;

    /**
     * Defaults to Proxy
     */
    public RequestCreateServer(String apiKey) {
        this(ServerType.PROXY, null, null, apiKey);
    }

    /**
     * Defaults to lobby
     *
     * @param gameType Type
     */
    public RequestCreateServer(GameType gameType, String apiKey) {
        this(ServerType.LOBBY, gameType, null, apiKey);
    }

    /**
     * Defaults to Mini
     *
     * @param gameType Type
     * @param gameMode Mode
     */
    public RequestCreateServer(GameType gameType, GameMode gameMode, String apiKey) {
        this(ServerType.MINI, gameType, gameMode, apiKey);
    }

    public RequestCreateServer(Meta meta) {
        this.serverType = meta.get("serverType");
        this.apiKey = meta.get("apiKey");
        this.gameType = meta.get("gameType");
        this.gameMode = meta.get("gameMode");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();

        meta.set("serverType", serverType);
        meta.set("apiKey", apiKey);
        if (gameType != null) meta.set("gameType", null);
        if (gameMode != null) meta.set("gameMode", null);

        return meta;
    }
}
