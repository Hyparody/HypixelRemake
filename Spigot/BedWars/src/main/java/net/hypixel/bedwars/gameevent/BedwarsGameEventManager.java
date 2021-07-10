package net.hypixel.bedwars.gameevent;

import net.hypixel.bedwars.Bedwars;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Manages the BedwarsGameEvents
 * When one event ends the next one is automatically started
 */
public class BedwarsGameEventManager {
    public Bedwars game;
    public Queue<BedwarsGameEvent> eventQueue = new LinkedList<>();

    public BedwarsGameEventManager(Bedwars game) {
        this.game = game;
    }

    public void update() {
        BedwarsGameEvent nextEvent = eventQueue.peek();
        if(nextEvent !=  null) {
            if(--nextEvent.countDown <= 0) {
                nextEvent.apply(game);
                eventQueue.poll();
            }
        }
    }
}
