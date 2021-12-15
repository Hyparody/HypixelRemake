package net.hypixel.network.master.balance.matchmaker;

import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.packet.balance.request.RequestDequeuePlayer;
import net.hypixel.network.packet.balance.request.RequestEnterMatchMaker;
import net.hypixel.network.packet.balance.request.RequestExitMatchMaker;
import net.hypixel.network.packet.balance.request.RequestQueuePlayer;
import net.hypixel.network.packet.balance.response.ResponseQueuePlayer;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.group.IdentifiedQueuedGroup;
import net.hypixel.network.master.balance.group.QueuedGroup;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class MasterMatchMaker {
    public Logger logger = LoggerFactory.getLogger("MatchMaker");

    private final ReentrantLock lock = new ReentrantLock();
    private final Map<GameMode, ModeMatchMaker> matchMakers = new HashMap<>();

    //Queue
    private final Map<QueuedGroup, GameMode> queue = new HashMap<>();

    public MasterMatchMaker() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
    }

    /**
     * Get the match maker for the specified game mode
     */
    public ModeMatchMaker getMatchMaker(GameMode mode) {
        lock.lock();
        try {
            return matchMakers.get(mode);
        } finally {
            lock.unlock();
        }
    }

    public void initMatchMakers() {
        lock.lock();
        matchMakers.clear();
        try {
            //Add match makers for each mode
            GameTypes.REGISTRY.asMap().forEach((identifier, type) ->
                    type.modeRegistry.asMap().forEach((modeIdentifier, mode) ->
                            addMatchMaker(new ModeMatchMaker(mode))));
        } finally {
            lock.unlock();
        }
    }

    public void addMatchMaker(ModeMatchMaker matchMaker) {
        lock.lock();
        matchMakers.put(matchMaker.getMode(), matchMaker);
        lock.unlock();
    }

    public void update() {
        lock.lock();
        for (Iterator<Map.Entry<QueuedGroup, GameMode>> iterator = queue.entrySet().iterator(); iterator.hasNext(); ) {
            Map.Entry<QueuedGroup, GameMode> entry = iterator.next();

            ModeMatchMaker matchMaker = getMatchMaker(entry.getValue());

            if (matchMaker == null) {
                iterator.remove();
                return;
            }

            if (matchMaker.update(entry.getKey()) != null) {
                iterator.remove();
            }
        }
        lock.unlock();
    }

    public boolean queue(QueuedGroup group, GameMode mode) {
        if (getMatchMaker(mode) == null)
            return false;

        lock.lock();
        queue.put(group, mode);
        lock.unlock();

        return true;
    }

    public GameMode dequeue(QueuedGroup group) {
        lock.lock();
        GameMode result = queue.remove(group);
        lock.unlock();
        return result;
    }

    public GameMode getQueuedMode(QueuedGroup group) {
        lock.lock();
        GameMode mode = queue.get(group);
        lock.unlock();
        return mode;
    }

    @MasterRequestSubscription
    private void onRequestEnterMatchMaker(Instance instance, RequestEnterMatchMaker request) {
        logger.debug("Instance " + instance.serverInfo.name + " entered matchmaker (capacity=" + request.getCapacity() + ", currentPlayers=" + request.getCurrPlayers() + ")");
        ModeMatchMaker matchMaker = getMatchMaker(instance.getMode());
        instance.getMatchHelper().setCapacity(request.getCapacity());
        matchMaker.addInstance(instance);

        // TODO move? maybe make a packet for when instance ends the game?
        instance.incrementGameNum();
    }

    @MasterRequestSubscription
    private void onRequestExitMatchMaker(Instance instance, RequestExitMatchMaker request) {
        logger.debug("Instance " + instance.serverInfo.name + " left matchmaker");
        ModeMatchMaker matchMaker = getMatchMaker(instance.getMode());
        matchMaker.removeInstance(instance);
    }

    @MasterRequestSubscription
    private void onRequestQueuePlayer(Server server, RequestQueuePlayer request) {
        logger.debug("Got queue request (player=" + request.player + ", mode=" + request.mode.dbName + ")");

        ModeMatchMaker matchMaker = getMatchMaker(request.mode);

        if (matchMaker == null) { //Invalid mode
            server.getConnection().respond(request.reqId, new ResponseQueuePlayer(ResponseQueuePlayer.Result.INVALID_MODE));
            return;
        }

        logger.debug("Found matchmaker!");

        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player == null) {
            server.getConnection().respond(request.reqId, new ResponseQueuePlayer(ResponseQueuePlayer.Result.INVALID_PLAYER));
            return;
        }

        logger.debug("Loaded player!");

        ManagedParty party = MasterControl.getInstance().partyManager.byPlayer(player.id);
        if (party == null) {
            logger.debug("Queueing without party");
            //Dequeue player
            dequeue(player.getSoloQueuedGroup());

            //Queue player
            queue(player.getSoloQueuedGroup(), request.mode);
        } else {
            logger.debug("Queueing with party");
            if (party.getAsMember(player.id).title != Party.Title.LEADER) {
                server.getConnection().respond(request.reqId, new ResponseQueuePlayer(ResponseQueuePlayer.Result.NOT_PARTY_LEADER));
                return;
            }

            if (party.size() > request.mode.maxPartySize) {
                server.getConnection().respond(request.reqId, new ResponseQueuePlayer(ResponseQueuePlayer.Result.PARTY_TOO_LARGE));
                return;
            }

            //Dequeue all PLAYERS in the party
            party.getPlayers().forEach(pId -> {
                MasterPlayer pl = MasterControl.getInstance().getPlayer(pId);
                if (pl != null) {
                    dequeue(pl.getSoloQueuedGroup());
                }
            });

            //Queue the party
            queue(new IdentifiedQueuedGroup(party::getPlayers, party.getId()), request.mode);
        }

        server.getConnection().respond(request.reqId, new ResponseQueuePlayer(ResponseQueuePlayer.Result.SUCCESS));
    }

    @MasterRequestSubscription
    private void onDequeuePlayer(Server server, RequestDequeuePlayer request) {
        MasterPlayer player = MasterControl.getInstance().getPlayer(request.player);
        if (player == null)
            return;

        Party party = MasterControl.getInstance().partyManager.byPlayer(request.player);

        dequeue(player.getSoloQueuedGroup());

        if (party != null) {
            if (party.getAsMember(player.id).title != Party.Title.LEADER) {
                return;
            }
            dequeue(new IdentifiedQueuedGroup(party::getPlayers, party.getId()));
        }
    }
}
