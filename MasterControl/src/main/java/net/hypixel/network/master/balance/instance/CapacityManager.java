package net.hypixel.network.master.balance.instance;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class CapacityManager {
    private final ReentrantLock lock = new ReentrantLock(true);
    private int capacity = 0;
    private int numPlayers = 0;
    private final Set<UUID> reserved = new HashSet<>();

    public boolean reserve(Collection<UUID> ids) {
        lock.lock();
        if(reserved.size() + numPlayers > capacity) {
            lock.unlock();
            return false;
        }
        reserved.addAll(ids);
        lock.unlock();
        return true;
    }

    public void release(UUID id) {
        lock.lock();
        reserved.remove(id);
        lock.unlock();
    }

    public void setCapacity(int capacity) {
        lock.lock();
        this.capacity = capacity;
        lock.unlock();
    }

    public void setNumPlayers(int numPlayers) {
        lock.lock();
        this.numPlayers = numPlayers;
        lock.unlock();
    }

    public int getVacant() {
        lock.lock();
        int num = capacity - numPlayers;
        lock.unlock();
        return num;
    }

    public int getCapacity() {
        lock.lock();
        int cap = capacity;
        lock.unlock();
        return cap;
    }

    public int getNumPlayers() {
        lock.lock();
        int num = numPlayers;
        lock.unlock();
        return num;
    }
}
