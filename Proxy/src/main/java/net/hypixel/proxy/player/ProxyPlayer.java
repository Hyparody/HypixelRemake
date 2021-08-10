package net.hypixel.proxy.player;

import net.hypixel.network.base.player.HypixelPlayer;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class ProxyPlayer extends HypixelPlayer {
    public ProxyPlayer(UUID id, String name, JsonMeta data) {
        super(id, name, data);
    }
}
