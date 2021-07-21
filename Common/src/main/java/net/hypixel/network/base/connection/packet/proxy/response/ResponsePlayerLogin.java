package net.hypixel.network.base.connection.packet.proxy.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponsePlayerLogin extends ConnResponse {
    public int result; // 0 - allowed, 1 - disallowed
    public String msg = "";

    public ResponsePlayerLogin(int result, String msg) {
        this.result = result;
        this.msg = msg;
    }

    public ResponsePlayerLogin(Meta meta) {
        this.result = meta.get("result");
        this.msg = meta.get("msg");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("result", result);
        meta.set("msg", msg);
        return meta;
    }
}
