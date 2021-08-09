package net.hypixel.network.master.party;


import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.PartyManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class MasterPartyManager extends PartyManager<ManagedParty> {

    private final PartyRequestHandler requestHandler = new PartyRequestHandler();

    @Override
    protected ManagedParty getNewParty() {
        return new ManagedParty(this);
    }
}
