package net.hypixel.network.api.priv.party;

import java.util.UUID;

public abstract class PartyManager<P extends ManagedParty> {
    public abstract P getParty(UUID player);
    public abstract void setPlayerParty(UUID player, P party);
}
