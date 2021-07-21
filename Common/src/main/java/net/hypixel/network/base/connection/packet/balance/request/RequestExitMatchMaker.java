package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestExitMatchMaker extends ConnRequest {

    public RequestExitMatchMaker() {
    }

    public RequestExitMatchMaker(Meta meta) {}

    @Override
    public Meta serialize() {
        return new Meta();
    } //TODO
}
