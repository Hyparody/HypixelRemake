package net.hypixel.network.api.priv.party;

import net.hypixel.network.master.party.MasterPartyManager;

import java.util.UUID;

public class ManagedParty extends Party {
    public final MasterPartyManager manager;

    public ManagedParty(MasterPartyManager manager) {
        this.manager = manager;
    }

    /**
     * Add a player to this net.hypixel.network.master.party. Calls manager.setPlayerParty(player, this).
     */
    @Override
    public void addPlayer(UUID player) {
        manager.setPlayerParty(player, this);
    }

    @Override
    public void removePlayer(UUID player) {
        manager.setPlayerParty(player, null);
    }

    /**
     * Send notification to players in net.hypixel.network.master.party
     */
    public void notifyJoin(String playerName) {

    }

    /**
     * Send notification to players in net.hypixel.network.master.party
     */
    public void notifyInvite(String playerName) {

    }

    /**
     * Send notification to players in net.hypixel.network.master.party
     */
    public void notify(String messages) { //TODO make base components or similar

    }
}
