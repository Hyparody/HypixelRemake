package net.hypixel.network.base.connection.packet.servermanager.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.network.base.ServerType;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class RequestGetJar extends ConnRequest {
    public String path;

    public RequestGetJar(Meta meta) {
        this.path = meta.get("path");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("path", path);
        return meta;
    }
}
