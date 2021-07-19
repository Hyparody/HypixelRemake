package net.hypixel.network.master.party;

import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.api.priv.party.PartyMember;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.packet.party.request.*;
import net.hypixel.network.base.connection.packet.party.response.ResponseCreateParty;
import net.hypixel.network.base.connection.packet.party.response.ResponsePartyInvite;
import net.hypixel.network.base.connection.packet.party.response.ResponsePartyJoin;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

public class PartyRequestHandler {

    public PartyRequestHandler() {
        RequestSubscriptions.getInstance().subscribe(this);
    }

    //TODO Might switch party client to the proxy instead of instances as it might reduce latency (player.proxy instead of player.getServer())

    /**
     * Check if owner is already in a party,
     * Create party,
     * Send notices to party's player's servers,
     * Send result to origin instance.
     */
    @RequestSubscription
    private void onCreate(Instance instance, RequestCreateParty request) {//TODO ResponseCreateParty
        MasterPlayer owner = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.initialPlayer);
        MasterPlayer invite = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.initialInvite);

        if (owner != null && invite != null) {

            //Get party manager.
            MasterPartyManager manager = MasterControl.getInstance().partyManager;

            //Try to create the party.
            ManagedParty party = manager.createParty(new PartyMember(owner.id, owner.name));

            //Check if they were already in a party.
            if (party == null) {
                //Failed due to already being in a party.
                instance.getConnection().respond(request.reqId, new ResponseCreateParty(ResponseCreateParty.CreatePartyResult.ALREADY_IN_PARTY));
            } else {

                party.invites.put(invite.id, System.currentTimeMillis());

                //TODO create function to get display name of a player (with rank n shit)

                ConnRequest notice = new RequestPartyInviteNotice(owner.name, invite.id, invite.name, invite.name);

                //Send notice
                invite.getServer().thenAccept((s) -> {
                    if (s != null) {
                        s.getConnection().request(notice);
                    }
                });

                //Send success as the result.
                instance.getConnection().respond(request.reqId, new ResponseCreateParty(ResponseCreateParty.CreatePartyResult.SUCCESS));
            }
        } else {
            //Failed (can't find MasterPlayer instances).
            instance.getConnection().respond(request.reqId, new ResponseCreateParty(ResponseCreateParty.CreatePartyResult.FAILURE));
        }
    }

    /**
     * Check if invitee exists,
     * Check if party exists,
     * Check if invitee is already invited,
     * Add player to invite list,
     * Send notices,
     * Send result.
     */
    @RequestSubscription
    private void onInvite(Instance instance, RequestPartyInvite request) {
        MasterPlayer inviter = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.inviter);
        MasterPlayer invitee = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);

        if(invitee == null) {
            //Failed, invitee doesn't exist.
            instance.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.INVALID_PLAYER));
            return;
        }

        ManagedParty party = MasterControl.getInstance().partyManager.byId(request.partyId);
        if(party == null) {
            //Failed, party doesn't exist.
            instance.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.INVALID_PARTY));
            return;
        }

        Long prev = party.invites.putIfAbsent(invitee.id, System.currentTimeMillis());
        if(prev != null) {
            //Failed, already invited.
            instance.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.ALREADY_INVITED));
            return;
        }

        //Send notifications.
        ConnRequest notice = new RequestPartyInviteNotice(inviter != null ? inviter.name : "God", invitee.id, invitee.name, invitee.name);
        invitee.getServer().thenAccept(s -> { if(s != null) s.getConnection().request(notice); });
        sendToUniqueInstancesInParty(party, notice);

        //Success.
        instance.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.SUCCESS));
    }

    /**
     * Check if party exists,
     * Check if player exists,
     * Check if player is invited or if the join is forced,
     * Add player to party,
     * Send notices,
     * Send result.
     */
    @RequestSubscription
    private void onJoin(Instance instance, RequestPartyJoin request) {
        ManagedParty party = MasterControl.getInstance().partyManager.byId(request.partyId);
        if(party == null) {
            instance.getConnection().respond(request.reqId, new ResponsePartyJoin(false));
            return;
        }

        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if(player == null) {
            instance.getConnection().respond(request.reqId, new ResponsePartyJoin(false));
            return;
        }

        //Check if invited or the join is forced
        if(party.invites.remove(player.id) == null && !request.force) {
            instance.getConnection().respond(request.reqId, new ResponsePartyJoin(false));
            return;
        }

        //Add player to party
        ManagedParty prev = MasterControl.getInstance().partyManager.setPlayerParty(new PartyMember(player.id, player.name), party);

        //Send notices
        if(prev != null) { //Shouldn't really happen except for maybe admins playing around, but just in case.
            sendToUniqueInstancesInParty(prev, new RequestPartyLeave(player.id, player.id, false));
        }

        sendToUniqueInstancesInParty(party, request);

        //Send result
        instance.getConnection().respond(request.reqId, new ResponsePartyJoin(true));
    }

    @RequestSubscription
    private void onLeave(Instance instance, RequestPartyLeave request) {
        //TODO
    }

    public static void sendToUniqueInstancesInParty(Party party, ConnRequest request) {
        List<PartyMember> members = party.getPlayers();
        List<MasterPlayer> players = new ArrayList<>();
        members.forEach(p -> {
            MasterPlayer mPlayer = MasterControl.getInstance().proxyManager.playerManager.getPlayer(p.id);
            if(mPlayer != null) players.add(mPlayer);
        });

        ReentrantLock lock = new ReentrantLock();
        Set<Instance> set = new HashSet<>();

        for (MasterPlayer player : players) {
            player.getServer().thenAccept(s -> {
                if(s == null) return;
                lock.lock();
                if(set.add(s)) {
                    s.getConnection().request(request);
                }
                lock.unlock();
            });
        }
    }
}
