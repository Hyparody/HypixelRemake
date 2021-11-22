package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

public class RequestExitMatchMaker extends ConnRequest {

    public RequestExitMatchMaker() {
    }

    public RequestExitMatchMaker(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    } //TODO
}
