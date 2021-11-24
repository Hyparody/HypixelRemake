package net.hypixel.network.packet.master.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;

@AllArgsConstructor
@PacketInfo(name = "master_command_tab_complete_response")
public class ResponseMasterCommandTabComplete extends ConnResponse {
    public List<String> completions;

    public ResponseMasterCommandTabComplete(JsonMeta meta) {
        this.completions = meta.get("completions");
    }

    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("completions", completions);
        return meta;
    }
}
