package net.hypixel.util.lists;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Similar to ArrayList, but does not shift elements back, should be used if the index
 * of elements should not change
 *
 * @param <T> Type of the list
 */
public class NonCollapsingList<T> extends ArrayList<T> {
    public NonCollapsingList() {
        super();
    }

    public NonCollapsingList(Collection<T> other) {
        super(other);
    }

    public int addElement(T t) {
        int index = indexOf(null);
        if (index == -1) {
            index = size();
            super.add(t);
        } else {
            set(index, t);
        }
        return index;
    }

    @Override
    public boolean add(T t) {
        addElement(t);
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = indexOf(o);
        if (index == -1) return false;
        remove(index);
        return true;
    }

    @Override
    public T remove(int index) {
        T el = get(index);
        set(index, null);
        return el;
    }
}
