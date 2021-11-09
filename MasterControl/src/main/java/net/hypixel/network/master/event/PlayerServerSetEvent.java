package net.hypixel.network.master.event;

import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

public class PlayerServerSetEvent extends MasterEvent {
    private final MasterPlayer player;
    private final Server server;

    public PlayerServerSetEvent(MasterPlayer player, Server server) {
        this.player = player;
        this.server = server;
    }

    public MasterPlayer getPlayer() {
        return player;
    }

    public Server getServer() {
        return server;
    }


}
