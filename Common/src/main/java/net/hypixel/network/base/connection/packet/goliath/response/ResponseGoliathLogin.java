package net.hypixel.network.base.connection.packet.goliath.response;

import net.hypixel.goliath.GoliathAccount;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponseGoliathLogin extends ConnResponse {

    private final boolean result; //Add message later?
    private final GoliathAccount account;

    public ResponseGoliathLogin(boolean result, GoliathAccount account) {
        this.result = result;
        this.account = account;
    }

    public ResponseGoliathLogin(Meta meta) {
        this.result = meta.get("result");
        this.account = meta.get("account");
    }

    public boolean isResult() {
        return result;
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("result", result);
        meta.set("account", account);
        return meta;
    }
}
