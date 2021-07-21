package net.hypixel.network.base.connection;

import net.hypixel.network.base.connection.packet.Packet;

public abstract class ConnResponse extends Packet {
    public long reqId;
    public long getRequestId() {
        return reqId;
    }
}
