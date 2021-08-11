package net.hypixel.network.master.key;

import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.event.MasterEvents;

import java.io.File;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class KeyManager {

    private final Map<String, MasterKey> keys = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    //TODO make masterKey store SHA256 hash of the actual key

    public KeyManager() {
        RequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, KeyManager.class);
    }

    public MasterKey generate(String name, int uses) {
        return new MasterKey(name, generateKey(), uses);
    }

    private String generateKey() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public MasterKey getKey(String key) {
        lock.lock();
        MasterKey masterKey = keys.get(key);
        lock.unlock();
        return masterKey;
    }

    /**
     * Try to use a key.
     */
    public boolean use(String key) {
        lock.lock();
        MasterKey masterKey = keys.get(key);
        lock.unlock();
        if (masterKey == null) return false;

        int curr;
        while ((curr = masterKey.uses.get()) > 0 && !masterKey.uses.compareAndSet(curr, curr - 1));

        if (curr == 0) return false; //It was 0 or was very recently changed to 0, disallow.

        if (curr == 1) { //It was 1, it is now 0, no more uses.
            lock.lock();
            keys.remove(key);
            lock.unlock();
        }

        return true;
    }

    public boolean peek(String key) {
        lock.lock();
        MasterKey masterKey = keys.get(key);
        lock.unlock();
        return masterKey != null && masterKey.uses.get() != 0; //Will only ever be 0 JUST before removal.
    }
}
