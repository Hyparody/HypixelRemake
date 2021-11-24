package net.hypixel.network.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "party_create")
public class RequestCreateParty extends ConnRequest {
    public UUID initialPlayer;
    public UUID initialInvite;

    public RequestCreateParty(UUID initialPlayer, UUID initialInvite) {
        this.initialPlayer = initialPlayer;
        this.initialInvite = initialInvite;
    }

    public RequestCreateParty(JsonMeta meta) {
        this.initialPlayer = meta.get("player");
        this.initialInvite = meta.get("invite");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", initialPlayer);
        meta.set("invite", initialInvite);
        return meta;
    }
}
