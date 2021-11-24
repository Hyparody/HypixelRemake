package net.hypixel.network.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.player.BasePlayerInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

//Proxy -> master & master -> proxy
@PacketInfo(name = "party_join_notice")
public class RequestPartyJoinNotice extends ConnRequest {

    public UUID partyId;
    public BasePlayerInfo player;
    public boolean force;

    public RequestPartyJoinNotice(UUID partyId, BasePlayerInfo player, boolean force) {
        this.partyId = partyId;
        this.player = player;
        this.force = force;
    }

    public RequestPartyJoinNotice(JsonMeta meta) {
        this.partyId = meta.get("party_id");
        this.player = meta.get("player");
        this.force = meta.get("force");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("party_id", partyId);
        meta.set("player", player);
        meta.set("force", force);
        return meta;
    }
}
