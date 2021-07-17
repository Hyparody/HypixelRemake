package net.hypixel.util.events;

import java.util.*;

//I think get() is still O(1) and O(n) where n is depth but depth will usually be small so its basically O(1)

/**
 * Creates a tree in which each node has a list of values and some children (may be empty).
 * get() returns all values encountered along the specified path.
 */
public class ReverseObjectTree<K, T> {

    private T value = null;
    private final Map<K, ReverseObjectTree<K, T>> children = new HashMap<>();

    public List<T> get(K[] key) {
        List<T> list = new ArrayList<>();
        get(key, 0, list);
        return list;
    }

    public void get(K[] key, int start, List<T> out) {
        out.add(value);

        if (start < key.length) {
            ReverseObjectTree<K, T> next = children.get(key[start]);
            if (next != null)
                next.get(key, start + 1, out);
        }
    }

    public T getOrSetValue(K[] key, int start, T set) {
        if(start < key.length) {
            ReverseObjectTree<K, T> next = children.computeIfAbsent(key[start], (k) -> new ReverseObjectTree<>());
            return next.getOrSetValue(key, start + 1, set);
        }
        if(value == null) {
            value = set;
        }
        return value;
    }

    public void put(K[] key, T value) {
        put(key, 0, value);
    }

    public void put(K[] key, int start, T value) {
        if (start < key.length) {
            ReverseObjectTree<K, T> next = children.computeIfAbsent(key[start], (k) -> new ReverseObjectTree<>());
            next.put(key, start + 1, value);
        } else {
            this.value = value;
        }
    }

    public void remove(K[] key, int start) {
        if(start < key.length-1) {
            ReverseObjectTree<K, T> next = children.get(key[start]);
            if(next != null)
                next.remove(key, start + 1);
        } else if(start == key.length-1){
            children.remove(key[start]);
        }
    }
}
