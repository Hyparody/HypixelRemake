package net.hypixel.network.master.balance.instance;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

public class MatchHelper {
    private final ReentrantLock lock = new ReentrantLock(true);
    private int capacity = 0;
    private final Set<UUID> reserved = new HashSet<>();

    private final Supplier<Integer> playerCountProvider;

    public MatchHelper(Supplier<Integer> playerCountProvider) {
        this.playerCountProvider = playerCountProvider;
    }

    public boolean reserve(Collection<UUID> ids) {
        lock.lock();
        if(reserved.size() + playerCountProvider.get() > capacity) {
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


    public int getCapacity() {
        lock.lock();
        int cap = capacity;
        lock.unlock();
        return cap;
    }
}
