package net.hypixel.proxy.events;

import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PermissionCheckEvent;
import net.md_5.bungee.api.event.ServerDisconnectEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import java.io.Console;

public class PermissionEvents implements Listener {
    private HyProxy parent;

    public PermissionEvents(HyProxy parent) {
        this.parent = parent;
    }

    @EventHandler
    public void onPermCheck(PermissionCheckEvent event){
        if (!(event.getSender() instanceof ProxiedPlayer)) return;
        ProxyPlayer pl = parent.getPlayerManager().getPlayer((ProxiedPlayer) event.getSender());
        if (pl == null) return;
        event.setHasPermission(pl.getPermissionLevel() == PermissionLevel.ADMIN);
    }
}
