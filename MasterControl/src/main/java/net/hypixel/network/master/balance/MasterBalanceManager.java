package net.hypixel.network.master.balance;

import net.hypixel.network.base.connection.packet.balance.request.RequestUpdatePlayerCount;
import net.hypixel.network.base.connection.packet.basic.RequestIdentifyInstance;
import net.hypixel.network.base.connection.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseGetPlayerServer;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.balance.matchmaker.MasterMatchMaker;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MasterBalanceManager {

    //Instances
    private final Map<String, Instance> instances = new ConcurrentHashMap<>();

    //Match making
    private final MasterMatchMaker matchMaker = new MasterMatchMaker();

    public MasterBalanceManager() {
        RequestSubscriptions.getInstance().subscribe(this);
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

    @RequestSubscription //On Identify
    private void onIdentify(ServerConnection connection, RequestIdentifyInstance request) {
        Instance instance = new Instance(request.serverInfo, request.mode, connection, request.gameState, request.serverState);
        connection.parent = instance;
        addInstance(instance);

        System.out.println("Instance joined (" +
                String.join(", ", Arrays.asList(request.serverInfo.name, request.mode.toString(), request.gameState.toString(), request.serverState.toString()))
                + ")");
    }

    @RequestSubscription
    private void onUpdatePlayerCount(Instance instance, RequestUpdatePlayerCount request) { //Should be sent everytime a player joins (while in matchmaker)
        instance.getCapacityManager().setNumPlayers(request.count);
        request.joins.forEach(instance.getCapacityManager()::release);
    }

    @RequestSubscription
    private void onGetServer(Instance instance, RequestGetPlayerServer request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        if (player == null) {
            instance.getConnection().respond(request.reqId, new ResponseGetPlayerServer((String) null));
            return;
        }
        player.getServer().thenAccept((s) -> instance.getConnection().respond(request.reqId, new ResponseGetPlayerServer(s.getName())));
    }
}
