package net.hypixel.network.base.connection.packet.servermanager.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class RequestUpdateServerManager extends ConnRequest {
    public int hash;

    public RequestUpdateServerManager(Meta meta) {
        this.hash = meta.get("hash");
    }

    @Override
    public Meta serialize() {
        Meta ret = new Meta();
        ret.set("hash", this.hash);
        return ret;
    }
}
