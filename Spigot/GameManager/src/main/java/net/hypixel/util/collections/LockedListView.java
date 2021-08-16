//package net.hypixel.util.collections;
//
//import org.jetbrains.annotations.NotNull;
//
//import java.util.*;
//import java.util.concurrent.locks.ReentrantLock;
//import java.util.function.Consumer;
//import java.util.function.IntFunction;
//import java.util.function.Predicate;
//import java.util.function.UnaryOperator;
//import java.util.stream.Stream;
//
//public class LockedListView<T> implements List<T> {
//
//    private final ReentrantLock lock;
//    private final List<T> list;
//
//    private int lastReturnedSize = 0;
//
//    public LockedListView(List<T> list, ReentrantLock lock) {
//        this.list = list;
//        this.lock = lock;
//        lastReturnedSize = size();
//    }
//
//    @Override
//    public int size() {
//        lock.lock();
//        int size = list.size();
//        lock.unlock();
//        lastReturnedSize = size;
//        return size;
//    }
//
//    @Override
//    public boolean isEmpty() {
//        return size() == 0;
//    }
//
//    @Override
//    public boolean contains(Object o) {
//        lock.lock();
//        try {
//            return list.contains(o);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @NotNull
//    @Override
//    public Iterator<T> iterator() {
//        return null; //TODO
//    }
//
//    @Override
//    public void forEach(Consumer<? super T> action) {
//        Iterator<T> iterator = iterator();
//        while (iterator.hasNext()) {
//            T el = iterator.next();
//            action.accept(el);
//        }
//    }
//
//    @NotNull
//    @Override
//    public Object[] toArray() {
//        lock.lock();
//        Object[] arr = list.toArray();
//        lock.unlock();
//        return arr;
//    }
//
//    @Override
//    public <E> E[] toArray(IntFunction<E[]> generator) {
//        lock.lock();
//        try {
//            return list.toArray(generator);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public boolean add(T o) {
//        lock.lock();
//        try {
//            return list.add(o);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public boolean remove(Object o) {
//        lock.lock();
//        try {
//            return list.remove(o);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public boolean addAll(@NotNull Collection<? extends T> c) {
//        lock.lock();
//        try {
//            return list.addAll(c);
//        } finally {
//            lock.unlock();
//        }    }
//
//    @Override
//    public boolean removeIf(Predicate<? super T> filter) {
//        lock.lock();
//        try {
//            return list.removeIf(filter);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public boolean addAll(int index, @NotNull Collection c) {
//        throw new UnsupportedOperationException("addAll(index, collection) not supported.");
//    }
//
//    @Override
//    public void replaceAll(UnaryOperator operator) {
//        throw new UnsupportedOperationException("replaceAll not supported.");
//    }
//
//    @Override
//    public void sort(Comparator<? super T> c) {
//        lock.lock();
//        try {
//            list.sort(c);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public void clear() {
//        lock.lock();
//        list.clear();
//        lock.unlock();
//    }
//
//    @Override
//    public T get(int index) {
//        lock.lock();
//        try {
//            int size = list.size();
//            if (index >= size) {
//                if (index < lastReturnedSize)
//                    return null;
//                throw new IndexOutOfBoundsException("index: " + index + " in size: " + size);
//            } else {
//                return list.get(index);
//            }
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public T set(int index, Object element) {
//        throw new UnsupportedOperationException("set(index, element) not implemented.");
//    }
//
//    @Override
//    public void add(int index, T element) {
//        throw new UnsupportedOperationException("add(index, element) not implemented.");
//    }
//
//    @Override
//    public T remove(int index) {
//        throw new UnsupportedOperationException("Use an iterator, remove(index) is hard to implement in this list as indexes may change.");
//    }
//
//    @Override
//    public int indexOf(Object o) {
//        lock.lock();
//        try {
//            return list.indexOf(o);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public int lastIndexOf(Object o) {
//        lock.lock();
//        try {
//            return list.lastIndexOf(o);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @NotNull
//    @Override
//    public ListIterator<T> listIterator() {
//        throw new UnsupportedOperationException("listIterator is unsupported.");
//    }
//
//    @NotNull
//    @Override
//    public ListIterator<T> listIterator(int index) {
//        throw new UnsupportedOperationException("listIterator is unsupported.");
//    }
//
//    @NotNull
//    @Override
//    public List<T> subList(int fromIndex, int toIndex) {
//        throw new UnsupportedOperationException("Sublist is unsupported.");
//    }
//
//    @Override
//    public Spliterator<T> spliterator() {
//        lock.lock();
//        try {
//            List<T> copy = new ArrayList<>(list);
//            return copy.spliterator();
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public Stream<T> stream() {
//        lock.lock();
//        try {
//            List<T> copy = new ArrayList<>(list);
//            return copy.stream();
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public Stream<T> parallelStream() {
//        lock.lock();
//        try {
//            List<T> copy = new ArrayList<>(list);
//            return copy.parallelStream();
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public boolean retainAll(@NotNull Collection<?> c) {
//        lock.lock();
//        try {
//            return list.retainAll(c);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public boolean removeAll(@NotNull Collection<?> c) {
//        lock.lock();
//        try {
//            return list.removeAll(c);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @Override
//    public boolean containsAll(@NotNull Collection c) {
//        lock.lock();
//        try {
//            return list.containsAll(c);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    @NotNull
//    @Override
//    public <E> E[] toArray(@NotNull E[] a) {
//        lock.lock();
//        try {
//            return list.toArray(a);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    private class LockedListViewIterator implements Iterator<T> {
//
//        private T current = null;
//
//        @Override
//        public boolean hasNext() {
//
//        }
//
//        @Override
//        public T next() {
//            return null;
//        }
//
//        @Override
//        public void remove() {
//
//        }
//
//        @Override
//        public void forEachRemaining(Consumer<? super T> action) {
//
//        }
//    }
//}
