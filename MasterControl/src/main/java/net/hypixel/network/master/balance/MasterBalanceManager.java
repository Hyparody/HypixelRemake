package net.hypixel.network.master.balance;

import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.base.server.BasicServerReport;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.balance.matchmaker.MasterMatchMaker;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.RequestMaker;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.event.*;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;
import net.hypixel.network.packet.balance.request.RequestListInstances;
import net.hypixel.network.packet.balance.request.RequestSendLastMini;
import net.hypixel.network.packet.balance.response.ResponseListInstances;
import net.hypixel.network.packet.balance.response.ResponseSendLastMini;
import net.hypixel.network.packet.instance.request.RequestIdentifyInstance;
import net.hypixel.network.packet.instance.request.RequestUpdateGameState;
import net.hypixel.network.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.packet.proxy.response.ResponseGetPlayerServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MasterBalanceManager {
    public Logger logger = LoggerFactory.getLogger("BalanceManager");

    //Instances
    private final Map<String, Instance> instances = new ConcurrentHashMap<>();

    //Match making
    private final MasterMatchMaker matchMaker = new MasterMatchMaker();

    public MasterBalanceManager() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterBalanceManager.class);
        matchMaker.initMatchMakers();
    }

    public MasterMatchMaker getMatchMaker() {
        return matchMaker;
    }

    /**
     * Add an instance
     */
    public void addInstance(Instance instance) {
        this.instances.put(instance.getName(), instance);
    }

    /**
     * Get an instance by name
     */
    public Instance getInstance(String name) {
        return this.instances.get(name);
    }

    /**
     * Remove an instance by name
     */
    public void removeInstance(String name) {
        Instance inst = this.instances.remove(name);
        if (inst != null)
            this.matchMaker.getMatchMaker(inst.getMode()).removeInstance(inst); // Remove instance from matchmaker in case it never sends exit request
    }

    public Collection<Instance> getInstances() {
        return instances.values();
    }

    @MasterRequestSubscription //On Identify
    private void onIdentify(ServerConnection connection, RequestIdentifyInstance request) {
        HypixelMap map = MasterControl.getInstance().mapManager.getMap(request.map);
        Instance instance = new Instance(request.serverInfo, request.mode, connection, request.gameState, request.serverState, map);
        connection.parent = instance;
        addInstance(instance);

        logger.info("Instance joined (" +
                String.join(", ", Arrays.asList(request.serverInfo.name, request.mode.dbName, request.gameState.toString(), request.serverState.toString()))
                + ")");

        ServerIdentifyEvent event = new ServerIdentifyEvent(ServerType.MINI, instance);
        MasterEvents.getInstance().publish(event);
    }

    @MasterRequestSubscription
    private void onUpdateGameState(Instance instance, RequestUpdateGameState request) {
        instance.setGameState(request.gameState);
    }

    @MasterEventHandler
    private void onUpdatePlayerCount(PlayerServerSetEvent event) {
        if (event.getServer() instanceof Instance) {
            ((Instance) event.getServer()).getMatchHelper().release(event.getPlayer().getUniqueId());
        }
    }

    @MasterRequestSubscription
    private void onGetServer(RequestMaker maker, RequestGetPlayerServer request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player == null || player.getServer() == null) {
            maker.respond(request.reqId, new ResponseGetPlayerServer((ServerInfo) null));
            return;
        }
        maker.respond(request.reqId, new ResponseGetPlayerServer(player.getServer().getServerInfo()));
    }

    @MasterRequestSubscription
    private void onListInstances(RequestMaker maker, RequestListInstances request) {
        List<BasicServerReport> reportList = new ArrayList<>();
        for (Instance instance : getInstances()) {
            reportList.add(new BasicServerReport(ServerType.MINI,
                    instance.getServerInfo(),
                    instance.getMode().parent,
                    instance.getMode(),
                    instance.getMap().name,
                    instance.getPlayers().size()));
        }
        maker.respond(request.reqId, new ResponseListInstances(reportList));
    }

    @MasterEventHandler
    private void onDisconnect(ServerDisconnectEvent event) {
        if (event.server instanceof Instance) {
            logger.debug("Instance disconnected " + event.server.serverInfo.name);
            removeInstance(event.server.serverInfo.name);
        }
    }

    @MasterRequestSubscription
    private void onSendLastMini(RequestMaker maker, RequestSendLastMini request) {
        MasterPlayer player = MasterControl.getInstance().getPlayer(request.getPlayerId());

        if (player == null) {
            maker.respond(request.reqId, new ResponseSendLastMini(false, "Player not found."));
            return;
        }

        Instance instance = player.getLastMiniAssigned();
        if (instance == null) {
            maker.respond(request.reqId, new ResponseSendLastMini(false, "No last mini assigned."));
            return;
        }

        player.send(instance);

        maker.respond(request.reqId, new ResponseSendLastMini(true, instance.getServerInfo().name));
    }
}
