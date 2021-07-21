package net.hypixel.network.master.proxymanager;

import net.hypixel.network.base.connection.packet.basic.RequestIdentifyProxy;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.proxymanager.player.PlayerManager;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MasterProxyManager {

    public final PlayerManager playerManager = new PlayerManager();

    private final Map<String, Proxy> proxies = new ConcurrentHashMap<>();

    public MasterProxyManager() {
        RequestSubscriptions.getInstance().subscribe(this);
    }

    public Proxy getProxy(String name) {
        return this.proxies.get(name);
    }

    public void addProxy(Proxy proxy) {
        this.proxies.put(proxy.getName(), proxy);
    }

    public void removeProxy(String name) {
        proxies.remove(name);
    }

    public Collection<Proxy> getProxies() {
        return proxies.values();
    }

    @RequestSubscription
    private void onIdentify(ServerConnection connection, RequestIdentifyProxy request) {
        Proxy proxy = new Proxy(request.name, request.serverState, connection);
        connection.parent = proxy;
        System.out.println("New proxy");
        addProxy(proxy);
    }
}
