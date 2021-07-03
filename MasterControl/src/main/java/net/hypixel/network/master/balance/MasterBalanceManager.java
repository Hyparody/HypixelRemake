package net.hypixel.network.master.balance;

import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.balance.matchmaker.MasterMatchMaker;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MasterBalanceManager {

    //Instances
    private final Map<String, Instance> instances = new ConcurrentHashMap<>();

    //Match making
    private final MasterMatchMaker matchMaker = new MasterMatchMaker();

    public MasterBalanceManager() {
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
}
