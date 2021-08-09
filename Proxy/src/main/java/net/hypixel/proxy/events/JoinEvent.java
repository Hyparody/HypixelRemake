package net.hypixel.proxy.events;

import net.md_5.bungee.api.event.PlayerHandshakeEvent;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.md_5.bungee.event.EventHandler;

public class JoinEvent {
    @EventHandler
    public void onJoin(ServerConnectEvent ev) {
        if (ev.getReason() == ServerConnectEvent.Reason.JOIN_PROXY) {
            // TODO: Send to default server
            ev.getPlayer().connectToLimbo(null); // Send to limbo for now (basically queue)
        }
    }
}
