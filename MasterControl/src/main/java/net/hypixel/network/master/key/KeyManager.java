package net.hypixel.network.master.key;

import net.hypixel.network.master.connection.RequestSubscription;
import net.hypixel.network.master.connection.RequestSubscriptions;
import net.hypixel.network.master.event.MasterEvents;
import net.ultragrav.serializer.JsonMeta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class KeyManager {
    public Logger logger = LoggerFactory.getLogger("KeyManager");

    private final Map<String, MasterKey> keys = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final File file = new File("api-keys.json");

    public KeyManager() {
        logger.info("Initializing KeyManager...");
        RequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, KeyManager.class);

        logger.debug("Loading keys...");
        loadKeys();
    }

    /**
     * Load keys from json file.
     */
    public void loadKeys() {
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            StringBuilder stringBuilder = new StringBuilder();
            reader.lines().forEach(stringBuilder::append);
            JsonMeta meta = JsonMeta.fromJson(stringBuilder.toString());

            List<MasterKey> readKeys = new ArrayList<>();

            for (String key : meta.getKeys()) {
                JsonMeta keyMeta = meta.get(key);
                MasterKey masterKey = new MasterKey(keyMeta);
                logger.debug("Loaded key: " + masterKey.key);
                readKeys.add(masterKey);
            }

            lock.lock();
            for (MasterKey readKey : readKeys) {
                keys.put(readKey.name, readKey);
            }
            logger.debug("Loaded " + keys.size() + " keys!");
            lock.unlock();

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Save the keys to a json file.
     */
    public void saveKeys() {
        try (FileWriter fileWriter = new FileWriter(file)) {

            JsonMeta meta = new JsonMeta();
            lock.lock();
            for (Map.Entry<String, MasterKey> entry : keys.entrySet()) {
                meta.set(entry.getKey(), entry.getValue().serialize());
            }
            lock.unlock();

            fileWriter.write(meta.toJson());
            fileWriter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public MasterKey generate(String name, int uses) {
        MasterKey key = new MasterKey(name, generateKey(), uses);
        lock.lock();
        keys.put(name, key);
        lock.unlock();
        return key;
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
        while ((curr = masterKey.uses.get()) > 0 && !masterKey.uses.compareAndSet(curr, curr - 1)) ;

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
