package net.hypixel.network.api.priv.party;

import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

public class ManagedParty extends Party {
    public final PartyManager<ManagedParty> manager;

    public ManagedParty(PartyManager<ManagedParty> manager) {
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

    @Override
    public JsonMeta toJsonMeta() {
        JsonMeta meta = new JsonMeta();
        List<UUID> players = getPlayers(); //Makes a copy
        meta.set("players", players);
        return meta;
    }

    /**
     * Send notification to players in party
     */
    public void notifyJoin(String playerName) {

    }

    /**
     * Send notification to players in the party
     */
    public void notifyInvite(String playerName) {

    }

    /**
     * Send notification to players in the party
     */
    public void notify(String messages) { //TODO make base components or similar

    }
}
