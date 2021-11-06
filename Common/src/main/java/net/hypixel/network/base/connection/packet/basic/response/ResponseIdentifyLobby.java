package net.hypixel.network.base.connection.packet.basic.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

@AllArgsConstructor
public class ResponseIdentifyLobby extends ConnResponse {
    public int id;

    public ResponseIdentifyLobby(Meta meta) {
        this.id = meta.get("id");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("id", id);
        return meta;
    }
}
