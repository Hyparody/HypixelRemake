package net.hypixel.network.master.balance;

import net.hypixel.network.base.connection.packet.balance.request.RequestUpdatePlayerCount;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.balance.matchmaker.MasterMatchMaker;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;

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
    public Collection<Instance> getInstances() {
        return instances.values();
    }


    @RequestSubscription
    private void onUpdatePlayerCount(Instance instance, RequestUpdatePlayerCount request) {
        instance.getCapacityManager().setNumPlayers(request.count);
    }

}
