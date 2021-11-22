package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

/**
 * Requests a list of all connected proxies.
 */
public class RequestListProxies extends ConnRequest {

    public RequestListProxies() {}
    public RequestListProxies(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
