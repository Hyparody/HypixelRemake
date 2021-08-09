package net.hypixel.proxy.server;

import net.hypixel.proxy.HyProxy;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

public class ServerManager {
    private HyProxy parent;

    private Map<String, ServerInfo> loadedServers = new HashMap<>();

    public ServerManager(HyProxy parent) {
        this.parent = parent;
    }

    public ServerInfo getServer(net.hypixel.network.base.ServerInfo info) {
        if (loadedServers.containsKey(info.name)) return loadedServers.get(info.name);

        ServerInfo srv = ProxyServer.getInstance().constructServerInfo(info.name, new InetSocketAddress(info.ip, info.port), "", true);
        loadedServers.put(info.name, srv);
        return srv;
    }
}
