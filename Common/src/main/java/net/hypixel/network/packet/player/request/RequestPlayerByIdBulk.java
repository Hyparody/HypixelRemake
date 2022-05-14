package net.hypixel.network.packet.player.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

@PacketInfo(name = "player_by_id_bulk")
public class RequestPlayerByIdBulk extends ConnRequest {
        public List<UUID> ids;
        public List<String> requestedData;

        public RequestPlayerByIdBulk(List<UUID> ids, List<String> requestedData) {
            this.ids = ids;
            this.requestedData = requestedData;
        }

        public RequestPlayerByIdBulk(JsonMeta meta) {
            this.ids = meta.get("ids");
            this.requestedData = meta.get("req_data");
        }

        @Override
        public JsonMeta serialize() {
            JsonMeta meta = new JsonMeta();
            meta.set("ids", ids);
            meta.set("req_data", requestedData);
            return meta;
        }
}
