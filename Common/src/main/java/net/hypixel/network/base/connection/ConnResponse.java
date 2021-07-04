package net.hypixel.network.base.connection;

import net.hypixel.network.base.connection.packet.Packet;
import net.ultragrav.serializer.Meta;

public abstract class ConnResponse extends Packet {
    public long reqId;
    public abstract Meta getData();

    public long getRequestId() {
        return reqId;
    }
}
