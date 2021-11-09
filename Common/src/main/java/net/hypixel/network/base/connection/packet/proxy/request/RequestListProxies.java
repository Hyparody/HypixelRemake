package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

/**
 * Requests a list of all connected proxies.
 */
public class RequestListProxies extends ConnRequest {

    public RequestListProxies() {}
    public RequestListProxies(Meta meta) {}

    @Override
    public Meta serialize() {
        return new Meta();
    }
}
