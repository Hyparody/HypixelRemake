package net.hypixel.proxy.party;

import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.PartyManager;
import net.hypixel.network.base.connection.packet.party.request.RequestPartyJoinNotice;
import net.hypixel.network.subscriptions.RequestSubscription;

import java.util.UUID;

public class ProxyPartyManager extends PartyManager {

    public ProxyPartyManager() {

    }

    @Override
    protected ManagedParty getNewParty() {
        return new ManagedParty(this);
    }

    public void updatePlayerParty(UUID player, UUID partyId) {
        if (player == null)
            return;
        if (partyId == null) {
            setPlayerParty(player, null);
            return;
        }

        getLock().lock();
        ManagedParty party = byId(partyId);
        if (party == null) {
            party = getNewParty();
            party.setId(partyId);
        }
        setPlayerParty(player, party);
        getLock().unlock();
    }

    @RequestSubscription
    private void onJoin(RequestPartyJoinNotice notice) {
        if (notice.partyId == null)
            return;
        updatePlayerParty(notice.player.id, notice.partyId);
    }
}
