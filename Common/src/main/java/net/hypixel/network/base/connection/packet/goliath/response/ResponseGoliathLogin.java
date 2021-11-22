package net.hypixel.network.base.connection.packet.goliath.response;

import net.hypixel.goliath.GoliathAccount;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

public class ResponseGoliathLogin extends ConnResponse {

    private final boolean result; //Add message later?
    public final GoliathAccount account;

    public ResponseGoliathLogin(boolean result, GoliathAccount account) {
        this.result = result;
        this.account = account;
    }

    public ResponseGoliathLogin(JsonMeta meta) {
        this.result = meta.get("result");
        this.account = meta.get("account");
    }

    public boolean isResult() {
        return result;
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("result", result);
        meta.set("account", account);
        return meta;
    }
}
