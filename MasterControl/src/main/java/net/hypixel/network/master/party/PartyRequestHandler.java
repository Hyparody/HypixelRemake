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
     * Check if owner is already in a party,
     * Create party,
     * Send notices to party's player's proxies,
     * Send result to origin proxy.
     */
    @MasterRequestSubscription
    private void onCreate(Proxy proxy, RequestCreateParty request) {
        MasterPlayer owner = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.initialPlayer);
        MasterPlayer invite = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.initialInvite);

        if (owner != null && invite != null) {

            //Get party manager.
            MasterPartyManager manager = MasterControl.getInstance().partyManager;

            //Try to create the party.
            ManagedParty party = manager.createParty(owner.id);

            //Check if they were already in a party.
            if (party == null) {
                //Failed due to already being in a party.
                proxy.getConnection().respond(request.reqId, new ResponseCreateParty(ResponseCreateParty.CreatePartyResult.ALREADY_IN_PARTY));
            } else {

                party.invites.put(invite.id, System.currentTimeMillis());

                //TODO create function to get display name of a player (with rank n shit)

                ConnRequest notice = new RequestPartyInviteNotice(party.getId(), owner.name, owner.name, invite.id, invite.name, invite.name);

                //Send notices
                //To invitee's proxy (Invite notice)
                invite.proxy.getConnection().request(notice);
                //To owner's instance (Join notice)

                JsonMeta data = new JsonMeta();
                data.set("rank", owner.data.get("rank"));
                BasePlayerInfo basePlayerInfo = new BasePlayerInfo(owner.id, owner.name, data);

                if (owner.getServer() != null) {
                    owner.getServer().getConnection().request(new RequestPartyJoinNotice(party.getId(), basePlayerInfo, false));
                }

                //To owner's proxy
                owner.proxy.getConnection().request(new RequestPartyJoinNotice(party.getId(), basePlayerInfo, false));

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
        }

        Long prev = party.invites.putIfAbsent(invitee.id, System.currentTimeMillis());
        if (prev != null) {
            //Failed, already invited.
            proxy.getConnection().respond(request.reqId, new ResponsePartyInvite(ResponsePartyInvite.PartyInviteResult.ALREADY_INVITED, created));
            return;
        }

        //Send notifications.
        ConnRequest notice = new RequestPartyInviteNotice(party.getId(), inviter != null ? inviter.name : "God", inviter != null ? inviter.name : "God", invitee.id, invitee.name, invitee.name);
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
        JsonMeta data = new JsonMeta();
        data.set("rank", player.data.get("rank"));
        BasePlayerInfo basePlayerInfo = new BasePlayerInfo(player.id, player.name, data);

        RequestPartyJoinNotice notice = new RequestPartyJoinNotice(party.getId(), basePlayerInfo, request.force);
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

        Party party = MasterControl.getInstance().partyManager.byPlayer(player.id);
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

        ConnRequest notice = new RequestPartyLeaveNotice(playerInfo, initiatorInfo, request.kick);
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
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player == null) return;
        Party party = MasterControl.getInstance().partyManager.byPlayer(player.id);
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
    public static void sendToUniqueProxiesInParty(Party party, ConnRequest request) {
        Set<Proxy> set = new HashSet<>();
        for (UUID player : party.getPlayers()) {
            MasterPlayer mPlayer = MasterControl.getInstance().proxyManager.playerManager.getPlayer(player);
            if (mPlayer != null && set.add(mPlayer.proxy))
                mPlayer.proxy.getConnection().request(request);
        }
    }
}
