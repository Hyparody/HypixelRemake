package net.hypixel.util.concurrency;

import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Extension of ReentrantLock with a method to perform a Runnable
 */
public class CustomLock extends ReentrantLock {
    public CustomLock() {
        super();
    }

    public CustomLock(boolean fair) {
        super(fair);
    }

    /**
     * Perform a function with a return type on this lock
     *
     * @param sup Function
     * @param <T> Return type
     * @return Value returned by {@code sup}
     */
    public <T> T perform(Supplier<T> sup) {
        this.lock();
        try {
            return sup.get();
        } finally {
            this.unlock();
        }
    }

    /**
     * Perform a function on this lock
     *
     * @param run Function
     */
    public void perform(Runnable run) {
        this.lock();
        try {
            run.run();
        } finally {
            this.unlock();
        }
    }
}
