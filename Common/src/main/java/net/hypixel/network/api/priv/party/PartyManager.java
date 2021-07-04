package net.hypixel.network.api.priv.party;

import java.util.UUID;

public abstract class PartyManager<P extends ManagedParty> {
    public abstract P byPlayer(UUID player);
    public abstract P byId(UUID party);
    public abstract void setPlayerParty(PartyMember player, P party);
}
