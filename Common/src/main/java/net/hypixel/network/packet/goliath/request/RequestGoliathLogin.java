package net.hypixel.network.packet.goliath.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "goliath_login")
public class RequestGoliathLogin extends ConnRequest {
    private final String username;
    private final String password;

    public RequestGoliathLogin(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public RequestGoliathLogin(JsonMeta meta) {
        this.username = meta.get("username");
        this.password = meta.get("password");;
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("username", username);
        meta.set("password", password);
        return meta;
    }
}
