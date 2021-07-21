package net.hypixel.network.base.connection;

import net.hypixel.network.base.connection.packet.Packet;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public abstract class ConnRequest extends Packet {
    public long reqId = ThreadLocalRandom.current().nextLong();
    public Consumer<ConnResponse> callback = null;

    public ConnRequest setCallback(Consumer<ConnResponse> callback) {
        this.callback = callback;
        return this;
    }

    public long getRequestId() {
        return reqId;
    }
}
