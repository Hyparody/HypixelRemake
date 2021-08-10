package net.hypixel.network.base.connection.packet.basic.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class RequestGetServer extends ConnRequest {
    public String name;

    public RequestGetServer(Meta meta) {
        this.name = meta.get("name");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("name", name);
        return meta;
    }
}
