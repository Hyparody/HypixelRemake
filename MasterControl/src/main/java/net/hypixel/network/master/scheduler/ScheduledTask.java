package net.hypixel.network.master.scheduler;

public class ScheduledTask {
    private final Runnable runnable;
    private final int delay;
    private final boolean repeat;
    private final int repeatInterval;
    private int waitedTicks = 0;
    private boolean waitedDelay = false;

    public ScheduledTask(Runnable runnable, int delay, boolean repeat, int repeatInterval) {
        this.runnable = runnable;
        this.delay = delay;
        this.repeat = repeat;
        this.repeatInterval = repeatInterval;
    }

    public void run() {
        this.runnable.run();
        if (this.repeat) {
            this.waitedTicks = 0;
            this.waitedDelay = true;
        }
    }

    public boolean tick() {
        this.waitedTicks++;
        if (this.waitedTicks >= this.delay && !this.waitedDelay) {
            this.run();
            return true;
        }
        if (this.repeat && this.waitedTicks >= this.repeatInterval && this.waitedDelay) {
            this.run();
            return true;
        }
        return false;
    }

    public boolean isRepeat() {
        return repeat;
    }

    public int getDelay() {
        return delay;
    }

    public int getRepeatInterval() {
        return repeatInterval;
    }
}
