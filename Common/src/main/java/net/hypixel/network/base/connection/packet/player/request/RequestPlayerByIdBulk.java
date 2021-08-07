package net.hypixel.network.base.connection.packet.player.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.List;
import java.util.UUID;

public class RequestPlayerByIdBulk extends ConnRequest {

        public List<UUID> ids;
        public List<String> requestedData;

        public RequestPlayerByIdBulk(List<UUID> ids, List<String> requestedData) {
            this.ids = ids;
            this.requestedData = requestedData;
        }

        public RequestPlayerByIdBulk(Meta meta) {
            this.ids = meta.get("ids");
            this.requestedData = meta.get("req_data");
        }

        @Override
        public Meta serialize() {
            Meta meta = new Meta();
            meta.set("ids", ids);
            meta.set("req_data", requestedData);
            return meta;
        }
}
