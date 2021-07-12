package net.hypixel.network.master.proxymanager.player;

import net.hypixel.network.master.proxymanager.Proxy;

import java.util.UUID;

public class MasterPlayer {
    public final UUID id;
    public volatile Proxy proxy;
    public final String name;

    public MasterPlayer(UUID id, String name) {
        this.id = id;
        this.name = name;
    }
}
