package net.hypixel.network.master.scheduler;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

public class MasterScheduler {

    private static MasterScheduler instance;

    public static MasterScheduler getInstance() {
        return instance;
    }

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Set<ScheduledTask> taskList = new HashSet<>();

    public MasterScheduler() {
        instance = this;
    }

    public ScheduledTask schedule(Runnable runnable, int delay, int repeat) {
        if (delay < 0) throw new IllegalArgumentException("Delay must non negative");
        if (repeat <= 0) throw new IllegalArgumentException("Repeat must be positive");
        ScheduledTask task = new ScheduledTask(runnable, delay, true, repeat);
        lock.lock();
        try {
            taskList.add(task);
        } finally {
            lock.unlock();
        }
        return task;
    }

    public ScheduledTask schedule(Runnable runnable, int delay) {
        if (delay < 0) throw new IllegalArgumentException("Delay must non negative");
        ScheduledTask task = new ScheduledTask(runnable, delay, false, -1);
        lock.lock();
        try {
            taskList.add(task);
        } finally {
            lock.unlock();
        }
        return task;
    }

    public ScheduledTask synchronize(Runnable runnable) {
        ScheduledTask task = new ScheduledTask(runnable, 0, false, -1);
        lock.lock();
        try {
            taskList.add(task);
        } finally {
            lock.unlock();
        }
        return task;
    }

    public void cancel(ScheduledTask task) {
        lock.lock();
        try {
            taskList.remove(task);
        } finally {
            lock.unlock();
        }
    }

    public void tick() {
        lock.lock();
        try {
            taskList.removeIf(task -> {
                try {
                    return task.tick() && !task.isRepeat();
                } catch(Throwable e) {
                    e.printStackTrace();
                    return true;
                }
            });
        } finally {
            lock.unlock();
        }
    }
}
