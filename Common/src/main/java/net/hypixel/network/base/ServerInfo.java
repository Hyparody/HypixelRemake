package net.hypixel.network.base;

import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

import java.util.Objects;

public class ServerInfo implements MetaSerializable {
    public final String name;
    public final String ip;
    public final int port;

    public ServerInfo(String name, String ip, int port) {
        this.name = name;
        this.ip = ip;
        this.port = port;
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("name", name);
        meta.set("ip", ip);
        meta.set("port", port);
        return meta;
    }

    public static ServerInfo deserialize(Meta meta) {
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
