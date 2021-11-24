package net.hypixel.network.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "list_lobbies")
public class RequestListLobbies extends ConnRequest {
    public RequestListLobbies() {}
    public RequestListLobbies(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
