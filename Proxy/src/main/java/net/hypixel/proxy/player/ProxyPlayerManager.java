package net.hypixel.proxy.player;

import net.hypixel.network.base.player.HypixelPlayerManager;
import net.hypixel.proxy.MasterConnectionManager;
import net.hypixel.proxy.player.ProxyPlayer;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class ProxyPlayerManager extends HypixelPlayerManager<ProxyPlayer> {
    public ProxyPlayerManager(MasterConnectionManager client) {
        super(client);
    }

    public void update() {
        flushSaveQueue();
    }

    public ProxyPlayer getPlayer(ProxiedPlayer player) {
        return getPlayer(player.getUniqueId());
    }
}
