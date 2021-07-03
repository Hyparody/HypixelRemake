package net.hypixel.network.base.connection;

import net.hypixel.network.base.connection.packet.Packet;
import net.ultragrav.serializer.Meta;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public abstract class ConnRequest extends Packet {
    public long reqId = ThreadLocalRandom.current().nextLong();
    public Consumer<ConnResponse> callback = null;
    public abstract Meta getData();

    public long getRequestId() {
        return reqId;
    }
}
