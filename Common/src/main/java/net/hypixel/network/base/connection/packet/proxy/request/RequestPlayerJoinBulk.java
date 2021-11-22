package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.Map;
import java.util.UUID;

/**
 * Probably used when a proxy that already contains players connects
 */
public class RequestPlayerJoinBulk extends ConnRequest {

    public Map<UUID, String> players;

    public RequestPlayerJoinBulk(Map<UUID, String> players) {
        this.players = players;
    }

    public RequestPlayerJoinBulk(JsonMeta meta) {
        this.players = meta.get("players");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("players", players);
        return meta;
    }
}
