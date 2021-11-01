package net.hypixel.network.master.balance;

import net.hypixel.network.base.connection.packet.balance.request.RequestUpdatePlayerCount;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyInstance;
import net.hypixel.network.base.connection.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseGetPlayerServer;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.balance.matchmaker.MasterMatchMaker;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.event.MasterEventHandler;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.event.ServerDisconnectEvent;
import net.hypixel.network.master.event.ServerIdentifyEvent;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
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
        this.instances.remove(name);
    }

    public Collection<Instance> getInstances() {
        return instances.values();
    }

    @MasterRequestSubscription //On Identify
    private void onIdentify(ServerConnection connection, RequestIdentifyInstance request) {
        Instance instance = new Instance(request.serverInfo, request.mode, connection, request.gameState, request.serverState);
        connection.parent = instance;
        addInstance(instance);

        logger.info("Instance joined (" +
                String.join(", ", Arrays.asList(request.serverInfo.name, request.mode.dbName, request.gameState.toString(), request.serverState.toString()))
                + ")");

        ServerIdentifyEvent event = new ServerIdentifyEvent(ServerType.MINI, instance);
        MasterEvents.getInstance().publish(event);
    }

    @MasterRequestSubscription
    private void onUpdatePlayerCount(Instance instance, RequestUpdatePlayerCount request) { //Should be sent everytime a player joins (while in matchmaker)
        instance.getCapacityManager().setNumPlayers(request.count);
        request.joins.forEach(instance.getCapacityManager()::release);
    }

    @MasterRequestSubscription
    private void onGetServer(Instance instance, RequestGetPlayerServer request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player == null) {
            instance.getConnection().respond(request.reqId, new ResponseGetPlayerServer((String) null));
            return;
        }
        player.getServer().thenAccept((s) -> instance.getConnection().respond(request.reqId, new ResponseGetPlayerServer(s.getName())));
    }

    @MasterEventHandler
    private void onDisconnect(ServerDisconnectEvent event) {
        if (event.server instanceof Instance) {
            removeInstance(event.server.serverInfo.name);
        }
    }
}
