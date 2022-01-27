package net.hypixel.network.packet.master.request;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.packet.Packet;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@RequiredArgsConstructor
@PacketInfo(name = "master_redirect")
public class RequestRedirect extends ConnRequest {
    public final String target;
    public final ConnRequest request;
    public boolean response = false;

    public RequestRedirect(JsonMeta meta) {
        this.target = meta.get("target");
        this.request = ConnRequest.deserialize(new GravSerializer(meta.<byte[]>get("request")));
        this.response = meta.get("response");
    }

    @Override
    public JsonMeta serialize() {
        GravSerializer ser = new GravSerializer();
        Packet.serialize(ser, request);
        return new JsonMeta()
                .set("target", target)
                .set("request", ser.toByteArray())
                .set("response", response);
    }
}
