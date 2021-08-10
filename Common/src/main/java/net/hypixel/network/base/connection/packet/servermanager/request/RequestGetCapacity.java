package net.hypixel.network.base.connection.packet.servermanager.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestGetCapacity extends ConnRequest {
    public RequestGetCapacity(Meta meta) {}

    @Override
    public Meta serialize() {
        return new Meta();
    }
}
