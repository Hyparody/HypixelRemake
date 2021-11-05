package net.hypixel.proxy.events;

import net.hypixel.StaticConfig;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.event.ServerDisconnectEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.ultragrav.chat.builder.ChatBuilder;
import net.ultragrav.chat.converters.BungeeTextConverter;

public class DisconnectEvent implements Listener {
    private HyProxy parent;

    public DisconnectEvent(HyProxy parent) {
        this.parent = parent;
    }

    @EventHandler
    public void onDisconnect(ServerDisconnectEvent ev) {
        ProxiedPlayer pl = ev.getPlayer();
//        ProxyPlayer player = parent.getPlayerManager().getPlayer(pl);
//
//        ServerInfo oldServer = ev.getTarget();
//
//        player.sendToLobby(player.getLastLobby()).thenAccept(success -> {
//            if (!success)
//                pl.connectToLimbo(null);
//        });
    }
}
