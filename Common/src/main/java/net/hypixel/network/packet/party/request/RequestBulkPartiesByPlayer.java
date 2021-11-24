package net.hypixel.network.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

/**
 * Maybe implement?
 * Enforce a max size of 100
 */
@PacketInfo(name = "party_by_player_bulk")
public class RequestBulkPartiesByPlayer extends ConnRequest {
    @Override
    public JsonMeta serialize() {
        return null;
    }
}
