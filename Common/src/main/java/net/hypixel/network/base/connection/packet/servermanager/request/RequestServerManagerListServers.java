package net.hypixel.network.base.connection.packet.servermanager.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestServerManagerListServers extends ConnRequest {

    public RequestServerManagerListServers() {
    }

    public RequestServerManagerListServers(Meta meta) {}

    @Override
    public Meta serialize() {
        return new Meta();
    }
}
