package net.hypixel.proxy.player;

import net.hypixel.network.base.player.HypixelPlayer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class ProxyPlayer extends HypixelPlayer {


    public ProxyPlayer(ProxiedPlayer player, JsonMeta data) {
        super(player.getUniqueId(), player.getName(), data);
    }
}
