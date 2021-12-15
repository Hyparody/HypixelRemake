package net.hypixel.network.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "assign_join_server")
public class RequestAssignJoinServer extends ConnRequest {
    private UUID id;

    public RequestAssignJoinServer(UUID id) {
        this.id = id;
    }

    public RequestAssignJoinServer(JsonMeta meta) {
        this.id = meta.get("id");
    }

    public UUID getId() {
        return id;
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta().set("id", id);
    }
}

