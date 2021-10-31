package net.hypixel.gamemanager.queue;

import lombok.Getter;
import lombok.Setter;

// TODO: Make a way to access current and total player count (countdown starts at certain player count, and speeds up if game full)
@Getter
public class QueueState {
    @Getter
    @Setter
    private Status status = Status.WAITING;

    @Setter
    private int waitTicks = 0; //Ticks waited
    private int startTicks; //Start at this many ticks
    private Runnable callback;

    private int reqPlayers;

    public QueueState(int startTicks, int reqPlayers, Runnable callback) {
        this.startTicks = startTicks;
        this.reqPlayers = reqPlayers;
        this.callback = callback;
    }

    public void updatePlayerCount(int players) {
        if (players < this.reqPlayers) {
            status = Status.WAITING;
            this.waitTicks = 0;
        } else {
            status = Status.COUNTING_DOWN;
        }
        if (players == this.reqPlayers) {
            // TODO: Reduce countdown, right?
        }
    }

    public String getScoreboard() {
        return switch (status) {
            case WAITING -> "Waiting...";
            case COUNTING_DOWN -> "Starting in &a" + ((startTicks - waitTicks) / 20) + "s";
            case ENDED -> "";
        };
    }

    /**
     * Update, increments wait ticks
     */
    public void update() {
        if (status == Status.COUNTING_DOWN) {
            if (waitTicks++ >= startTicks) {
                callback.run();
                status = Status.ENDED;
            }
        }
    }

    public enum Status {
        WAITING, COUNTING_DOWN, ENDED
    }
}