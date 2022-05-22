package net.hypixel.network.master.party;

import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.party.request.*;
import net.hypixel.network.packet.party.response.*;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.Proxy;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;
import net.hypixel.player.BasePlayerInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class PartyRequestHandler {

    public PartyRequestHandler() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
    }

    /**
     * Check if invitee exists,
     * Check if party exists,
     * Check if invitee is already invited,
     * Add player to invite list,
     * Send notices,
     * Send result.
     */
    @MasterRequestSubscription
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
            if (!request.createParty || inviter == null) {
                //Failed, party doesn't exist.
                proxy.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.INVALID_PARTY, false));
                return;
            }
            //Create party otherwise
            party = MasterControl.getInstance().partyManager.createParty(inviter.id);
            if (party == null) {
                proxy.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.FAILURE, false));
                return;
            }
            created = true;

            sendToUniqueProxiesInParty(party, new RequestPartyJoinNotice(party.getId(), inviter.createPartyInfo(), true));
        }

        Long prev = party.invites.putIfAbsent(invitee.id, System.currentTimeMillis());
        if (prev != null) {
            //Failed, already invited.
            proxy.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.ALREADY_INVITED, created));
            return;
        }

        //Send notifications.
        ConnRequest notice = new RequestPartyInviteNotice(party.getId(), inviter.createPartyInfo(), invitee.createPartyInfo());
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
    @MasterRequestSubscription
    private void onJoin(Server sender, RequestPartyJoin request) {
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
        boolean success = MasterControl.getInstance().partyManager.setPlayerPartyWeak(player.id, party);
        if (!success) {
            sender.getConnection().respond(request.reqId, new ResponsePartyJoin(ResponsePartyJoin.PartyJoinResult.ALREADY_IN_PARTY));
            return;
        }

        //Send notices
        RequestPartyJoinNotice notice = new RequestPartyJoinNotice(party.getId(), player.createPartyInfo(), request.force);
        sendToUniqueProxiesInParty(party, notice);

        if (player.getServer() != null) {
            player.getServer().getConnection().request(notice);
        }

        //Send result
        sender.getConnection().respond(request.reqId, new ResponsePartyJoin(ResponsePartyJoin.PartyJoinResult.SUCCESS));
    }

    @MasterRequestSubscription
    private void onLeave(Server sender, RequestPartyLeave request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player == null)
            return;

        MasterPlayer initiator = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.initiator);

        ManagedParty party = MasterControl.getInstance().partyManager.byPlayer(player.id);
        if (party == null)
            return;

        party.removePlayer(player.id);

        //Send notices

        BasePlayerInfo playerInfo = new BasePlayerInfo(player.id, player.name, new JsonMeta());
        BasePlayerInfo initiatorInfo = new BasePlayerInfo(initiator == null ? null : initiator.id,
                initiator == null ? "God" : initiator.name, new JsonMeta());
        playerInfo.data.set("rank", player.data.get("rank"));
        if (initiator != null) {
            initiatorInfo.data.set("rank", initiator.data.get("rank"));
        }

        ConnRequest notice = new RequestPartyLeaveNotice(player.createPartyInfo(), initiator == null ? null : initiator.createPartyInfo(), request.kick);
        sendToUniqueProxiesInParty(party, notice);

        if (player.getServer() != null) {
            player.getServer().getConnection().request(notice);
        }
    }

    /**
     * Pretty much just forward it to the proxies of the party
     */
    @MasterRequestSubscription
    private void onChat(Object left, RequestPartyChat request) {
        ManagedParty party = MasterControl.getInstance().partyManager.byId(request.partyId);
        if (party == null) return;
        sendToUniqueProxiesInParty(party, request);
    }

    @MasterRequestSubscription
    private void byId(Server sender, RequestPartyById request) {
        sender.getConnection().respond(request.reqId, new ResponsePartyById(MasterControl.getInstance().partyManager.byId(request.id)));
    }

    @MasterRequestSubscription
    private void byPlayer(Server sender, RequestPartyByPlayer request) {
        sender.getConnection().respond(request.reqId, new ResponsePartyByPlayer(MasterControl.getInstance().partyManager.byPlayer(request.player)));
    }

    /**
     * Sends a request to all unique instances in a party.
     *
     * @param party   the party to send the request to
     * @param request the request to send
     */
    public static void sendToUniqueInstancesInParty(Party party, ConnRequest request) {
        List<UUID> members = party.getPlayers();
        List<MasterPlayer> players = new ArrayList<>();
        members.forEach(p -> {
            MasterPlayer mPlayer = MasterControl.getInstance().proxyManager.playerManager.getPlayer(p);
            if (mPlayer != null) players.add(mPlayer);
        });

        ReentrantLock lock = new ReentrantLock();
        Set<Instance> set = new HashSet<>();

        for (MasterPlayer player : players) {
            if (player.getServer() != null) {
                lock.lock();
                try {
                    player.getServer().getConnection().request(request);
                } finally {
                    lock.unlock();
                }
            }
        }
    }

    /**
     * Sends a request to all unique proxies in the given party.
     *
     * @param party   The party to send the request to.
     * @param request The request to send.
     */
    public static void sendToUniqueProxiesInParty(ManagedParty party, ConnRequest request) {
        Set<Proxy> set = new HashSet<>();
        for (UUID player : party.getPlayers()) {
            MasterPlayer mPlayer = MasterControl.getInstance().proxyManager.playerManager.getPlayer(player);
            if (mPlayer != null && set.add(mPlayer.proxy))
                mPlayer.proxy.getConnection().request(request);
        }
        for (UUID player : party.invites.keySet()) {
            MasterPlayer mPlayer = MasterControl.getInstance().proxyManager.playerManager.getPlayer(player);
            if (mPlayer != null && set.add(mPlayer.proxy))
                mPlayer.proxy.getConnection().request(request);
        }
    }
}
