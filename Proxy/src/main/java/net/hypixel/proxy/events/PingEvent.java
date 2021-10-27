package net.hypixel.proxy.events;

import net.hypixel.StaticConfig;
import net.hypixel.proxy.HyProxy;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.ultragrav.chat.builder.ChatBuilder;
import net.ultragrav.chat.converters.BungeeTextConverter;

public class PingEvent implements Listener {
    private HyProxy parent;

    public PingEvent(HyProxy parent) {
        this.parent = parent;
    }

    @EventHandler
    public void onPing(ProxyPingEvent ev) {
        ServerPing ping = ev.getResponse();
        ping.setDescriptionComponent(new ChatBuilder()
                .addText("&7             &a" + StaticConfig.serverName + " Network  &c[1.8-1.17]\n")
                .addText("&7           &6&lSPOOKTACULAR &5&lHALLOWEEN")
                .convert(BungeeTextConverter.INSTANCE));
    }
}
