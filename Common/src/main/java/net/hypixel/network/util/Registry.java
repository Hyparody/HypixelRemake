package net.hypixel.network.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class Registry<I, T> {
    private final Map<I, T> identifierToObject = new HashMap<>();
    private final Map<Integer, T> idToObject = new HashMap<>();
    private final Map<T, Integer> objectToId = new HashMap<>();
    private final Map<T, I> objectToIdentifier = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    private final AtomicInteger idCounter = new AtomicInteger();


    /**
     * Registers the given object with the given identifier.
     *
     * @param identifier The identifier to use.
     * @param object     The object to register.
     * @param id         The id to use.
     * @return The object.
     */
    public <B extends T> B register(I identifier, B object, int id) {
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

    /**
     * Registers the given object with the given identifier.
     *
     * @param identifier The identifier to use.
     * @param object     The object to register.
     * @return The object.
     */
    public <B extends T> B register(I identifier, B object) {
        lock.lock();
        try {
            int id;
            while (idToObject.containsKey(id = idCounter.getAndIncrement())) ;
            register(identifier, object, id);
        } finally {
            lock.unlock();
        }
        return object;
    }

    /**
     * Gets the object registered with the given identifier.
     *
     * @param identifier The identifier to use.
     * @return The object.
     */
    public T get(I identifier) {
        lock.lock();
        try {
            return identifierToObject.get(identifier);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Gets the object registered with the given identifier.
     *
     * @param id The id to use.
     * @return The object.
     */
    public T get(int id) {
        lock.lock();
        try {
            return idToObject.get(id);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Gets the identifier registered with the given object.
     *
     * @param object The object to use.
     * @return The identifier.
     */
    public I getIdentifier(T object) {
        lock.lock();
        try {
            return objectToIdentifier.get(object);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Gets the id registered with the given identifier.
     *
     * @param identifier The identifier to use.
     * @return The id.
     */
    public int getIdByIdentifier(I identifier) {
        lock.lock();
        try {
            return objectToId.get(identifierToObject.get(identifier));
        } finally {
            lock.unlock();
        }
    }

    /**
     * Gets the id registered with the given object.
     *
     * @param object The object to use.
     * @return The id.
     */
    public int getId(T object) {
        lock.lock();
        try {
            return objectToId.get(object);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Assumes the given identifiers and ids.
     *
     * @param identifierToId The map of identifiers to ids.
     */
    public void assumeIds(Map<I, Integer> identifierToId) {
        lock.lock();
        try {
            Map<T, Integer> objectToIdCopy = new HashMap<>(objectToId);
            List<T> reAdd = new ArrayList<>();
            for (Map.Entry<I, Integer> entry : identifierToId.entrySet()) {
                T o = get(entry.getKey());
                if (o == null) continue;
                idToObject.remove(objectToIdCopy.get(o));
                objectToId.put(o, entry.getValue());
                T prev = idToObject.put(entry.getValue(), o);
                if (prev != null) {
                    reAdd.add(prev);
                }
            }

            for (T o : reAdd) {
                int id;
                while (idToObject.containsKey(id = idCounter.getAndIncrement())) ;
                idToObject.put(id, o);
                objectToId.put(o, id);
            }

        } finally {
            lock.unlock();
        }
    }

    /**
     * Clears the registry.
     */
    public void clear() {
        lock.lock();
        idCounter.set(0);
        idToObject.clear();
        objectToId.clear();
        identifierToObject.clear();
        objectToIdentifier.clear();
        lock.unlock();
    }

    /**
     * Gets the map of identifiers to objects.
     *
     * @return The map.
     */
    public Map<I, T> asMap() {
        return new HashMap<>(identifierToObject);
    }
}
