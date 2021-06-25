package net.hypixel.bedwars.gameevent;

import net.hypixel.bedwars.Bedwars;

import java.util.LinkedList;
import java.util.Queue;

public class BedwarsGameEventManager {

    public Bedwars game;
    public Queue<BedwarsGameEvent> eventQueue = new LinkedList<>();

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
