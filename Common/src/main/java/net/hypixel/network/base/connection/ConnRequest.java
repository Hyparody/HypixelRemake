package net.hypixel.network.base.connection;

import net.hypixel.network.base.connection.packet.Packet;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public abstract class ConnRequest extends Packet {
    public long reqId = ThreadLocalRandom.current().nextLong();
    public Consumer<ConnResponse> callback = null;
    public Runnable timeout = null;

    @SuppressWarnings("unchecked")
    public <T extends ConnResponse> ConnRequest setCallback(Consumer<T> callback) {
        this.callback = req -> callback.accept((T) req);
        return this;
    }

    public long getRequestId() {
        return reqId;
    }
}
