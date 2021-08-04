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

    /**
     * Atomically get the party of a player if they are in one, or create one if none exists.
     * @param player The player.
     * @return Created or not, the current party of the player.
     */
    public abstract P getOrCreateParty(PartyMember player);

    /**
     * @param player The initial player.
     * @return The new party or null if the player is already in a party.
     */
    public abstract P createParty(PartyMember player);
}
