package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.base.connection.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.group.IdentifiedQueuedGroup;
import net.hypixel.network.master.balance.group.QueuedGroup;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.Proxy;
import net.ultragrav.serializer.JsonMeta;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class MasterPlayer {
    public final UUID id;
    public final String name;
    public final Proxy proxy;
    public final JsonMeta data;

    public final Set<Server> trackingUpdates = new HashSet<>();

    public MasterPlayer(UUID id, String name, Proxy proxy, JsonMeta data) {
        this.id = id;
        this.name = name;
        this.proxy = proxy;
        this.data = data;
    }

    public CompletableFuture<Instance> getServer() {
        CompletableFuture<Instance> future = new CompletableFuture<>();
        proxy.getConnection().request(new RequestGetPlayerServer(id, (s) -> future.complete(MasterControl.getInstance().balanceManager.getInstance(s))));
        return future;
    }

    public QueuedGroup getSoloQueuedGroup() {
        return new IdentifiedQueuedGroup(() -> Collections.singletonList(id), id);
    }

    public void send(Instance server) {
        send(server, null);
    }

    public void send(Instance server, Consumer<Boolean> result) {
        proxy.send(this, server, result);
    }
}
