package net.hypixel.network.packet.instance.request;

import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "identify_instance")
public class RequestIdentifyInstance extends ConnRequest {
    public ServerInfo serverInfo;
    public GameMode mode;
    public String map;
    public GameState gameState;
    public ServerState serverState;

    public RequestIdentifyInstance(ServerInfo info, GameMode mode, String map, GameState gameState, ServerState serverState) {
        this.serverInfo = info;
        this.mode = mode;
        this.map = map;
        this.gameState = gameState;
        this.serverState = serverState;
    }

    public RequestIdentifyInstance(JsonMeta meta) {
        this.serverInfo = meta.get("info");
        this.mode = meta.get("mode");
        this.map = meta.get("map");
        this.gameState = meta.get("game_state");
        this.serverState = meta.get("server_state");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("info", serverInfo);
        meta.set("mode", mode);
        meta.set("map", map);
        meta.set("game_state", gameState);
        meta.set("server_state", serverState);
        return meta;
    }
}
