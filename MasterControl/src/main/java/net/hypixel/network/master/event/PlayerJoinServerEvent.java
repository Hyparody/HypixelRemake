package net.hypixel.network.master.event;

import net.hypixel.network.master.proxymanager.player.MasterPlayer;

public class PlayerJoinServerEvent extends MasterEvent {
    private final MasterPlayer player;

    public PlayerJoinServerEvent(MasterPlayer player) {
        this.player = player;
    }

    public MasterPlayer getPlayer() {
        return player;
    }
}
