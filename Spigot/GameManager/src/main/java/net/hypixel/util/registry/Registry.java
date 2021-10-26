package net.hypixel.util.registry;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.BiFunction;

public class Registry<I, T> {
    private Map<I, T> identifierToObject = new HashMap<>();
    private Map<Integer, T> idToObject = new HashMap<>();
    private Map<T, Integer> objectToId = new HashMap<>();
    private Map<T, I> objectToIdentifier = new HashMap<>();
    private ReentrantLock lock = new ReentrantLock();

    private AtomicInteger idCounter = new AtomicInteger();


    public T register(I identifier, T object, int id) {
        lock.lock();
        try {
            identifierToObject.put(identifier, object);
            idToObject.put(id, object);
            objectToId.put(object, id);
            objectToIdentifier.put(object, identifier);
        } finally {
            lock.unlock();
        }
        return object;
    }

    public <B extends T> B register(I identifier, B object) {
        lock.lock();
        try {
            int id;
            while(idToObject.containsKey(id = idCounter.getAndIncrement()));
            register(identifier, object, id);
        } finally {
            lock.unlock();
        }
        return object;
    }

    public T get(I identifier) {
        lock.lock();
        try {
            return identifierToObject.get(identifier);
        } finally {
            lock.unlock();
        }
    }

    public T get(int id) {
        lock.lock();
        try {
            return idToObject.get(id);
        } finally {
            lock.unlock();
        }
    }

    public I getIdentifier(T object) {
        lock.lock();
        try {
            return objectToIdentifier.get(object);
        } finally {
            lock.unlock();
        }
    }

    public Map<I, T> asMap() {
        return new HashMap<>(identifierToObject);
    }

    public <K, V> Map<K, V> createMultiKeyMap(BiFunction<I, T, K[]> keyGen, BiFunction<I, T, V> valGen) {
        Map<K, V> ret = new HashMap<>();
        for (Map.Entry<I, T> ent : identifierToObject.entrySet()) {
            for (K key : keyGen.apply(ent.getKey(), ent.getValue())) {
                ret.put(key, valGen.apply(ent.getKey(), ent.getValue()));
            }
        }
        return ret;
    }
    public <K, V> Map<K, V> createMap(BiFunction<I, T, K> keyGen, BiFunction<I, T, V> valGen) {
        Map<K, V> ret = new HashMap<>();
        for (Map.Entry<I, T> ent : identifierToObject.entrySet()) {
            ret.put(keyGen.apply(ent.getKey(), ent.getValue()), valGen.apply(ent.getKey(), ent.getValue()));
        }
        return ret;
    }
}
