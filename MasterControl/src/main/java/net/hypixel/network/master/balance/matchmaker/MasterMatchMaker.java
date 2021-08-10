package net.hypixel.network.master.balance.matchmaker;

import net.hypixel.network.base.connection.packet.balance.request.RequestEnterMatchMaker;
import net.hypixel.network.base.connection.packet.balance.request.RequestExitMatchMaker;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class MasterMatchMaker {
    private final ReentrantLock lock = new ReentrantLock();
    private final Map<GameType, ModeMatchMaker> matchMakers = new HashMap<>();

    public MasterMatchMaker() {
        RequestSubscriptions.getInstance().subscribe(this);
    }

    /**
     * Get the match maker for the specified game mode
     */
    public ModeMatchMaker getMatchMaker(GameType mode) {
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
            matchMakers.put(GameTypes.BED_WARS, new ModeMatchMaker(GameTypes.BED_WARS));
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
        ModeMatchMaker matchMaker = getMatchMaker(instance.getMode());
        matchMaker.addInstance(instance);
    }

    @RequestSubscription
    private void onRequestExitMatchMaker(Instance instance, RequestExitMatchMaker request) {
        ModeMatchMaker matchMaker = getMatchMaker(instance.getMode());
        matchMaker.removeInstance(instance);
    }
}
