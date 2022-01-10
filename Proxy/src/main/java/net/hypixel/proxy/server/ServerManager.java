package net.hypixel.proxy.server;

import net.hypixel.proxy.HyProxy;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ServerManager {
    private HyProxy parent;

    private Map<String, ServerInfo> loadedServers = new HashMap<>();

    public ServerManager(HyProxy parent) {
        this.parent = parent;
    }

    public CompletableFuture<ServerInfo> getServer(String name) {
        if (loadedServers.containsKey(name)) {
            return CompletableFuture.completedFuture(loadedServers.get(name));
        }

        return parent.connection.controller.getServer(name)
                .thenApply(res -> getServer(res.info));
    }

    public ServerInfo getServer(net.hypixel.network.base.server.ServerInfo info) {
        if (loadedServers.containsKey(info.name)) {
            ServerInfo srv = loadedServers.get(info.name);
            InetSocketAddress addr = (InetSocketAddress) srv.getSocketAddress();
            if (addr.getHostString().equals(info.ip) && addr.getPort() == info.port) {
                return loadedServers.get(info.name);
            }
        }

        ServerInfo srv = ProxyServer.getInstance().constructServerInfo(info.name, new InetSocketAddress(info.ip, info.port), "", true);
        loadedServers.put(info.name, srv);

        return srv;
    }
}
