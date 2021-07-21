package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.base.connection.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class MasterPlayer {
    public final UUID id;
    public final String name;
    public final net.hypixel.network.master.proxymanager.Proxy proxy;
    public volatile JsonMeta data = null;

    public MasterPlayer(UUID id, String name, net.hypixel.network.master.proxymanager.Proxy proxy) {
        this.id = id;
        this.name = name;
        this.proxy = proxy;
    }

    public CompletableFuture<Instance> getServer() {
        CompletableFuture<Instance> future = new CompletableFuture<>();
        proxy.getConnection().request(new RequestGetPlayerServer(id, (s) -> future.complete(MasterControl.getInstance().balanceManager.getInstance(s))));
        return future;
    }

    public void send(Instance server) {
        send(server, null);
    }

    public void send(Instance server, Consumer<Boolean> result) {
        proxy.send(this, server, result);
    }
}
