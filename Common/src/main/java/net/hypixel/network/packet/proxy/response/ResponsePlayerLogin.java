package net.hypixel.network.packet.proxy.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "player_login_response")
public class ResponsePlayerLogin extends ConnResponse {
    public int result; // 0 - allowed, 1 - disallowed
    public String msg = "";

    public ResponsePlayerLogin(int result, String msg) {
        this.result = result;
        this.msg = msg;
    }

    public ResponsePlayerLogin(JsonMeta meta) {
        this.result = meta.get("result");
        this.msg = meta.get("msg");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("result", result);
        meta.set("msg", msg);
        return meta;
    }
}
