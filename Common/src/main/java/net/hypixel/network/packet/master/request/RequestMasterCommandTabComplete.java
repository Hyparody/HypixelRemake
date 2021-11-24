package net.hypixel.network.packet.master.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@AllArgsConstructor
@PacketInfo(name = "master_command_tab_complete")
public class RequestMasterCommandTabComplete extends ConnRequest {
    public UUID player;
    public String command;

    public RequestMasterCommandTabComplete(JsonMeta meta) {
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
