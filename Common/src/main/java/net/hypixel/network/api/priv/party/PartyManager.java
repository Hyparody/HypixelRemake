package net.hypixel.network.api.priv.party;

import java.util.UUID;

public abstract class PartyManager<P extends ManagedParty> {
    public abstract P byPlayer(UUID player);
    public abstract P byId(UUID party);

    /**
     * @param player The player.
     * @param party The party.
     * @return The previous party or null if the player was not in a party.
     */
    public abstract P setPlayerParty(PartyMember player, P party);
}
