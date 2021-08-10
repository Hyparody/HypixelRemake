package net.hypixel.proxy;

import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.base.player.HypixelPlayerManager;
import net.hypixel.proxy.player.ProxyPlayer;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class ProxyPlayerManager extends HypixelPlayerManager<ProxyPlayer> {
    public ProxyPlayerManager(HyConnClient client) {
        super(client);
    }

    public ProxyPlayer getPlayer(ProxiedPlayer player) {
        return getPlayer(player.getUniqueId());
    }
}
