package net.hypixel.network.master.balance.matchmaker;

import net.hypixel.network.base.connection.packet.balance.request.RequestEnterMatchMaker;
import net.hypixel.network.base.connection.packet.balance.request.RequestExitMatchMaker;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class MasterMatchMaker {
    private final ReentrantLock lock = new ReentrantLock();
    private final Map<String, ModeMatchMaker> matchMakers = new HashMap<>();

    public MasterMatchMaker() {
        RequestSubscriptions.getInstance().subscribe(this);
    }

    /**
     * Get the match maker for the specified game mode
     */
    public ModeMatchMaker getMatchMaker(String mode) {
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
            //TODO
            matchMakers.put("bed_wars", new ModeMatchMaker("bed_wars"));
        } finally {
            lock.unlock();
        }
    }

    public void update() {
        lock.lock();
        matchMakers.values().forEach(ModeMatchMaker::update);
        lock.unlock();
    }


    @RequestSubscription
    private void onRequestEnterMatchMaker(Instance instance, RequestEnterMatchMaker request) {
        ModeMatchMaker matchMaker = getMatchMaker(request.getMode());
        matchMaker.addInstance(instance);
    }

    @RequestSubscription
    private void onRequestExitMatchMaker(Instance instance, RequestExitMatchMaker request) {
        ModeMatchMaker matchMaker = getMatchMaker(instance.getMode());
        matchMaker.removeInstance(instance);
    }
}
