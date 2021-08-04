package net.hypixel.network.master.party;

import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.api.priv.party.PartyMember;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.packet.party.request.*;
import net.hypixel.network.base.connection.packet.party.response.*;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnectionHolder;
import net.hypixel.network.master.proxymanager.Proxy;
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

    /**
     * Check if owner is already in a party,
     * Create party,
     * Send notices to party's player's proxies,
     * Send result to origin proxy.
     */
    @RequestSubscription
    private void onCreate(Proxy proxy, RequestCreateParty request) {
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
                proxy.getConnection().respond(request.reqId, new ResponseCreateParty(ResponseCreateParty.CreatePartyResult.ALREADY_IN_PARTY));
            } else {

                party.invites.put(invite.id, System.currentTimeMillis());

                //TODO create function to get display name of a player (with rank n shit)

                ConnRequest notice = new RequestPartyInviteNotice(owner.name, invite.id, invite.name, invite.name);

                //Send notices
                //To invitee's proxy (Invite notice)
                invite.proxy.getConnection().request(notice);
                //To owner's instance (Join notice)
                owner.getServer().thenAccept(s -> { if (s != null) s.getConnection().request(new RequestPartyJoinNotice(party.getId(), owner.id, owner.name, false)); });

                //Send success as the result.
                proxy.getConnection().respond(request.reqId, new ResponseCreateParty(ResponseCreateParty.CreatePartyResult.SUCCESS));
            }
        } else {
            //Failed (can't find MasterPlayer instances).
            proxy.getConnection().respond(request.reqId, new ResponseCreateParty(ResponseCreateParty.CreatePartyResult.FAILURE));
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
    private void onInvite(Proxy proxy, RequestPartyInvite request) {
        MasterPlayer inviter = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.inviter);
        MasterPlayer invitee = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);

        boolean created = false;

        if (invitee == null) {
            //Failed, invitee doesn't exist.
            proxy.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.INVALID_PLAYER, false));
            return;
        }

        ManagedParty party = request.partyId != null ?
                MasterControl.getInstance().partyManager.byId(request.partyId) :
                MasterControl.getInstance().partyManager.byPlayer(request.inviter);
        if (party == null) {
            if(!request.createParty || inviter == null) {
                //Failed, party doesn't exist.
                proxy.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.INVALID_PARTY, false));
                return;
            }
            //Create party otherwise
            party = MasterControl.getInstance().partyManager.createParty(new PartyMember(inviter.id, inviter.name));
            if(party == null) {
                proxy.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.FAILURE, false));
                return;
            }
            created = true;
        }

        Long prev = party.invites.putIfAbsent(invitee.id, System.currentTimeMillis());
        if (prev != null) {
            //Failed, already invited.
            proxy.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.ALREADY_INVITED, created));
            return;
        }

        //Send notifications.
        ConnRequest notice = new RequestPartyInviteNotice(inviter != null ? inviter.name : "God", invitee.id, invitee.name, invitee.name);
        invitee.proxy.getConnection().request(notice);
        sendToUniqueProxiesInParty(party, notice);

        //Success.
        proxy.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.SUCCESS, created));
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
    private void onJoin(ServerConnectionHolder sender, RequestPartyJoin request) {
        ManagedParty party = MasterControl.getInstance().partyManager.byId(request.partyIdentifier);
        if (party == null) {
            sender.getConnection().respond(request.reqId, new ResponsePartyJoin(ResponsePartyJoin.PartyJoinResult.INVALID_PARTY));
            return;
        }

        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player == null) {
            sender.getConnection().respond(request.reqId, new ResponsePartyJoin(ResponsePartyJoin.PartyJoinResult.FAILURE));
            return;
        }

        //Check if invited or the join is forced
        if (party.invites.remove(player.id) == null && !request.force) {
            sender.getConnection().respond(request.reqId, new ResponsePartyJoin(ResponsePartyJoin.PartyJoinResult.NOT_INVITED));
            return;
        }

        //Add player to party
        boolean success = MasterControl.getInstance().partyManager.setPlayerPartyWeak(new PartyMember(player.id, player.name), party);
        if (!success) {
            sender.getConnection().respond(request.reqId, new ResponsePartyJoin(ResponsePartyJoin.PartyJoinResult.ALREADY_IN_PARTY));
            return;
        }

        //Send notices
        RequestPartyJoinNotice notice = new RequestPartyJoinNotice(party.getId(), player.id, player.name, request.force);
        sendToUniqueProxiesInParty(party, notice);
        player.getServer().thenAccept((s -> {if (s != null) s.getConnection().request(notice); }));

        //Send result
        sender.getConnection().respond(request.reqId, new ResponsePartyJoin(ResponsePartyJoin.PartyJoinResult.SUCCESS));
    }

    @RequestSubscription
    private void onLeave(ServerConnectionHolder sender, RequestPartyLeave request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player == null)
            return;

        MasterPlayer initiator = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.initiator);

        Party party = MasterControl.getInstance().partyManager.byPlayer(player.id);
        if(party == null)
            return;

        party.removePlayer(new PartyMember(player.id, player.name));

        //Send notices
        ConnRequest notice = new RequestPartyLeaveNotice(player.id, player.name, request.initiator, initiator != null ? initiator.name : "God", request.kick);
        sendToUniqueProxiesInParty(party, notice);
        player.getServer().thenAccept((s) -> { if (s != null) s.getConnection().request(notice); });
    }

    /**
     * Pretty much just forward it to the proxies of the party
     */
    @RequestSubscription
    private void onChat(Object left, RequestPartyChat request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if(player == null) return;
        Party party = MasterControl.getInstance().partyManager.byPlayer(player.id);
        if(party == null) return;
        sendToUniqueProxiesInParty(party, request);
    }

    @RequestSubscription
    private void byId(ServerConnectionHolder sender, RequestPartyById request) {
        sender.getConnection().respond(request.reqId, new ResponsePartyById(MasterControl.getInstance().partyManager.byId(request.id)));
    }

    @RequestSubscription
    private void byPlayer(ServerConnectionHolder sender, RequestPartyByPlayer request) {
        sender.getConnection().respond(request.reqId, new ResponsePartyByPlayer(MasterControl.getInstance().partyManager.byPlayer(request.player)));
    }

    public static void sendToUniqueInstancesInParty(Party party, ConnRequest request) {
        List<PartyMember> members = party.getPlayers();
        List<MasterPlayer> players = new ArrayList<>();
        members.forEach(p -> {
            MasterPlayer mPlayer = MasterControl.getInstance().proxyManager.playerManager.getPlayer(p.id);
            if (mPlayer != null) players.add(mPlayer);
        });

        ReentrantLock lock = new ReentrantLock();
        Set<Instance> set = new HashSet<>();

        for (MasterPlayer player : players) {
            player.getServer().thenAccept(s -> {
                if (s == null) return;
                lock.lock();
                if (set.add(s)) {
                    s.getConnection().request(request);
                }
                lock.unlock();
            });
        }
    }

    public static void sendToUniqueProxiesInParty(Party party, ConnRequest request) {
        Set<Proxy> set = new HashSet<>();
        for (PartyMember player : party.getPlayers()) {
            MasterPlayer mPlayer = MasterControl.getInstance().proxyManager.playerManager.getPlayer(player.id);
            if (mPlayer != null && set.add(mPlayer.proxy)) mPlayer.proxy.getConnection().request(request);
        }
    }
}
