package net.hypixel.network.packet.balance.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "send_last_mini_response")
public class ResponseSendLastMini extends ConnResponse {

    private boolean result;
    private String msg;

    public ResponseSendLastMini(boolean result, String msg) {
        this.result = result;
        this.msg = msg;
    }

    public ResponseSendLastMini(JsonMeta meta) {
        result = meta.get("result");
        msg = meta.get("msg");
    }

    public String getMsg() {
        return msg;
    }

    public boolean getResult() {
        return result;
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta().set("result", result).set("msg", msg);
    }
}
