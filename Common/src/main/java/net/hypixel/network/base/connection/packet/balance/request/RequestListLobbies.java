package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestListLobbies extends ConnRequest {

    public RequestListLobbies() {}
    public RequestListLobbies(Meta meta) {}

    @Override
    public Meta serialize() {
        return new Meta();
    }
}
