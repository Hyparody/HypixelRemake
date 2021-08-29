package net.hypixel.gamemanager.party;

import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.PartyManager;
import net.hypixel.network.base.connection.packet.party.request.RequestPartyJoinNotice;
import net.hypixel.network.subscriptions.RequestSubscription;
import net.hypixel.network.subscriptions.RequestSubscriptions;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;

import java.util.UUID;

public class InstancePartyManager extends PartyManager {

    public InstancePartyManager() {
        RequestSubscriptions.getInstance().subscribe(this);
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
