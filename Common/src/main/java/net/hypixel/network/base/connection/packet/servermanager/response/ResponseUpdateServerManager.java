package net.hypixel.network.base.connection.packet.servermanager.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class ResponseUpdateServerManager extends ConnResponse {
    public boolean update;
    public final byte[] data;

    public ResponseUpdateServerManager(Meta meta) {
        this.update = meta.get("update");
        this.data = meta.getOrSet("data", null);
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("update", this.update);
        if (this.data != null)
            meta.set("data", this.data);
        return meta;
    }
}
