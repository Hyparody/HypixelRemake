package net.hypixel.network.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "party_chat")
public class RequestPartyChat extends ConnRequest {
    public UUID player;
    public String name;
    public String displayName;
    public String msg;

    public RequestPartyChat(UUID player, String name, String displayName, String msg) {
        this.player = player;
        this.name = name;
        this.displayName = displayName;
        this.msg = msg;
    }

    public RequestPartyChat(JsonMeta meta) {
        this.player = meta.get("player");
        this.name = meta.get("name");
        this.displayName = meta.get("display_name");
        this.msg = meta.get("msg");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        meta.set("name", name);
        meta.set("display_name", displayName);
        meta.set("msg", msg);
        return meta;
    }
}
