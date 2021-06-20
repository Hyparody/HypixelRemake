package net.hypixel.gamemanager.queue;

import lombok.Getter;
import lombok.Setter;

@Getter
public class QueueState {

    @Getter
    @Setter
    private Status status = Status.WAITING;

    private int waitTicks;
    private int startTicks;
    private Runnable callback;

    public QueueState(int startTicks, Runnable callback) {
        this.startTicks = startTicks;
    }

    public void update() {
        if(waitTicks++ >= startTicks)
            callback.run();
    }

    public enum Status {
        WAITING, COUNTING_DOWN, ENDED //TODO rename Status.COUNTING_DOWN?
    }
}