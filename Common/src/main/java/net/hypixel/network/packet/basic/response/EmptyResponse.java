package net.hypixel.network.packet.basic.response;

import lombok.NoArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

/**
 * This can be used to respond to any request
 * which needs to know it was received but
 * does not require data returned.
 */
@NoArgsConstructor
@PacketInfo(name = "empty_response")
public class EmptyResponse extends ConnResponse {
    public EmptyResponse(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
