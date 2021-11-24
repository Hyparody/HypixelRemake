package net.hypixel.network.base.connection.packet.master.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@AllArgsConstructor
@PacketInfo(name = "master_command")
public class RequestMasterCommand extends ConnRequest {
    public UUID player;
    public String command;

    public RequestMasterCommand(JsonMeta meta) {
        player = meta.get("player");
        command = meta.get("command");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        meta.set("command", command);
        return meta;
    }
}
