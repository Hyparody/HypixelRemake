package net.hypixel.gamemanager.queue;

import lombok.Getter;
import lombok.Setter;

// TODO: Make a way to access current and total player count (countdown starts at certain player count, and speeds up if game full)
@Getter
public class QueueState {
    @Getter
    @Setter
    private Status status = Status.WAITING;

    private int waitTicks; //Ticks waited
    private int startTicks; //Start at this many ticks
    private Runnable callback;

    public QueueState(int startTicks, Runnable callback) {
        this.startTicks = startTicks;
        this.callback = callback;
    }

    public void updatePlayerCount(int players) {
        // TODO: Handle player count
    }

    public void update() {
        if(waitTicks++ >= startTicks) {
            callback.run();
            status = Status.ENDED;
        }
    }

    // I think we can remove status, since the queue is deleted once countdown reaches zero
    public enum Status {
        WAITING, COUNTING_DOWN, ENDED //TODO rename Status.COUNTING_DOWN?
    }
}