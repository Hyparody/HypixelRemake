package net.hypixel.network.base.server;

import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

public class ServerInfo implements JsonMetaSerializable {
    public final String name;
    public final String ip;
    public final int port;

    public ServerInfo(String name, String ip, int port) {
        this.name = name;
        this.ip = ip;
        this.port = port;
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("name", name)
                .set("ip", ip)
                .set("port", port);
    }

    public static ServerInfo deserialize(JsonMeta meta) {
        return new ServerInfo(meta.get("name"), meta.get("ip"), meta.get("port"));
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return "ServerInfo{" +
                "name='" + name + '\'' +
                ", ip='" + ip + '\'' +
                ", port=" + port +
                '}';
    }
}
