package net.hypixel.network.base.connection.packet.goliath.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class ResponseGoliathLogin extends ConnResponse {

    private final boolean result; //Add message later?
    private final UUID accountId;
    private final JsonMeta accountData;

    public ResponseGoliathLogin(boolean result, UUID accountId, JsonMeta accountData) {
        this.result = result;
        this.accountId = accountId;
        this.accountData = accountData;
    }

    public ResponseGoliathLogin(Meta meta) {
        this.result = meta.get("result");
        this.accountId = meta.get("accountId");
        this.accountData = meta.get("accountData");
    }

    public boolean isResult() {
        return result;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public JsonMeta getAccountData() {
        return accountData;
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("result", result);
        meta.set("accountId", accountId);
        meta.set("accountData", accountData);
        return meta;
    }
}
