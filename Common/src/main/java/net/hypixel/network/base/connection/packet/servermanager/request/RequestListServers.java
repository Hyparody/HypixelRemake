package net.hypixel.network.base.connection.packet.servermanager.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestListServers extends ConnRequest {

    public RequestListServers() {
    }

    public RequestListServers(Meta meta) {}

    @Override
    public Meta serialize() {
        return new Meta();
    }
}
