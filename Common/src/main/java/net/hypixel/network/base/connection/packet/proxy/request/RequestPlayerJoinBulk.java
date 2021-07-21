package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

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

    public RequestPlayerJoinBulk(Meta meta) {
        this.players = meta.get("players");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("players", players);
        return meta;
    }
}
