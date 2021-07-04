package net.hypixel.network.master.balance.instance;

import java.util.concurrent.locks.ReentrantLock;

public class CapacityManager {
    private final ReentrantLock lock = new ReentrantLock(true);
    private int capacity = 0;
    private int numPlayers = 0;

    public boolean reserve(int num) {
        boolean result = false;
        lock.lock();
        if(numPlayers + num <= capacity) {
            result = true;
            numPlayers += num;
        }
        lock.unlock();
        return result;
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
