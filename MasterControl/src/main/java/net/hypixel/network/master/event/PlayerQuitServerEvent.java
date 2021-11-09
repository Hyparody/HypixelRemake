package net.hypixel.network.master.event;

import net.hypixel.network.master.proxymanager.player.MasterPlayer;

public class PlayerQuitServerEvent extends MasterEvent {
    private final MasterPlayer player;

    public PlayerQuitServerEvent(MasterPlayer player) {
        this.player = player;
    }

    public MasterPlayer getPlayer() {
        return player;
    }
}
