package net.hypixel.network.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

/**
 * Requests a list of all connected proxies.
 */
@PacketInfo(name = "list_proxies")
public class RequestListProxies extends ConnRequest {

    public RequestListProxies() {}
    public RequestListProxies(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
