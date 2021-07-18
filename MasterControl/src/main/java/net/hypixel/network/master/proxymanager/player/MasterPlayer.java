package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.proxymanager.Proxy;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;
import java.util.function.Consumer;

public class MasterPlayer {
    public final UUID id;
    public final String name;
    public volatile Proxy proxy;
    public volatile JsonMeta data = null;

    public MasterPlayer(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public void send(Instance server) {
        send(server, null);
    }

    public void send(Instance server, Consumer<Boolean> result) {
        proxy.send(this, server, result);
    }
}
