package net.hypixel.network.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

//@PacketInfo(name = "test_test")
public class RequestTest extends ConnRequest {

    public RequestTest() {}

    public RequestTest(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
