package net.hypixel.network.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "match_maker_exit")
public class RequestExitMatchMaker extends ConnRequest {

    public RequestExitMatchMaker() {
    }

    public RequestExitMatchMaker(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    } //TODO
}
