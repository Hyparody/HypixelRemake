package net.hypixel.network.master.party;

import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.PartyMember;
import net.hypixel.network.base.connection.packet.party.request.RequestCreateParty;
import net.hypixel.network.base.connection.packet.party.request.RequestPartyInviteNotice;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

public class PartyRequestHandler {

    public PartyRequestHandler() {
        RequestSubscriptions.getInstance().subscribe(this);
    }

    private void onCreate(RequestCreateParty request) {//TODO ResponseCreateParty
        MasterPlayer owner = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.initialPlayer);
        MasterPlayer invite = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.initialInvite);
        if(owner != null && invite != null) {
            MasterPartyManager manager = MasterControl.getInstance().partyManager;
            manager.getLock().lock();
            ManagedParty party = manager.byPlayer(owner.id);
            if(party != null) {
                manager.getLock().unlock(); //Do not remove
                //Deny due to already being in a party
            } else {
                party = manager.createParty(new PartyMember(owner.id, owner.name));
                manager.getLock().unlock(); //Do not remove

                party.invites.put(invite.id, System.currentTimeMillis());

                //TODO create function to get display name of a player (with rank n shit)
                invite.getServer().thenAccept((s) -> s.getConnection().request(new RequestPartyInviteNotice(owner.name, invite.id, invite.name, invite.name)));



            }
        } else {
            //Deny due to failure (cant find MasterPlayer instances)
        }
    }
}
