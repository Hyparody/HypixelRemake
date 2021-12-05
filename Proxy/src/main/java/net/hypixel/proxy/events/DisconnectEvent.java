package net.hypixel.proxy.events;

import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ServerKickEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class DisconnectEvent implements Listener {
    private HyProxy parent;

    public DisconnectEvent(HyProxy parent) {
        this.parent = parent;
    }

    @EventHandler
    public void onDisconnect(ServerKickEvent ev) {
        ProxiedPlayer pl = ev.getPlayer();
        ProxyPlayer player = parent.getPlayerManager().getPlayer(pl);

        ev.setCancelled(true);
        ServerInfo info = player.assignLobby(player.getLastLobby()).join();
        if (info == null) {
            ev.setCancelServer(ProxyServer.getInstance().getLimboInfo());
        } else {
            ev.setCancelServer(parent.getServerManager().getServer(info));
        }

        player.sendToLobby(player.getLastLobby()).thenAccept(success -> {
            if (!success) {
                player.sendMessage("&cA kick occurred in your connection, so you have been routed to limbo!");
                pl.sendMessage(ev.getKickReasonComponent());

                player.sendToLimbo();
            }
        });
    }
}
