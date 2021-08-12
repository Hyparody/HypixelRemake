package net.hypixel.network.base.connection.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.ServerType;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class RequestVerifyJar extends ConnRequest {
    public String path;
    public int hashCode;

    public RequestVerifyJar(Meta meta) {
        this.path = meta.get("path");
        this.hashCode = meta.get("hashCode");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("path", path);
        meta.set("hashCode", hashCode);
        return meta;
    }
}
