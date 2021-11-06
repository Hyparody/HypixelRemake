package net.hypixel.network.base.connection.packet.goliath.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.server.ServerType;
import net.ultragrav.serializer.Meta;

public class RequestIdentifyGoliath extends ConnRequest {
    public RequestIdentifyGoliath() {

    }

    public RequestIdentifyGoliath(Meta meta) {
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        return meta;
    }
}
