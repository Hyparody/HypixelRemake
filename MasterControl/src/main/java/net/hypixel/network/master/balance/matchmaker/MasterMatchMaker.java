package net.hypixel.network.master.balance.matchmaker;

import net.hypixel.network.api.priv.matchmaker.MatchMaker;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class MasterMatchMaker extends MatchMaker {
    private final ReentrantLock lock = new ReentrantLock();
    private final Map<String, ModeMatchMaker> matchMakers = new HashMap<>();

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

}
