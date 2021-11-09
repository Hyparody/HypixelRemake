package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestListInstances extends ConnRequest {

    public RequestListInstances() {}
    public RequestListInstances(Meta meta) {}

    @Override
    public Meta serialize() {
        return new Meta();
    }

}
