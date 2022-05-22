package net.hypixel.network.packet.party.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.network.packet.party.PartyPlayerInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@AllArgsConstructor
@PacketInfo(name = "party_chat")
public class RequestPartyChat extends ConnRequest {
    public UUID partyId;
    public PartyPlayerInfo player;
    public String msg;

    public RequestPartyChat(JsonMeta meta) {
        this.partyId = meta.get("partyId");
        this.player = meta.get("player");
        this.msg = meta.get("msg");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("partyId", partyId)
                .set("player", player)
                .set("msg", msg);
    }
}
