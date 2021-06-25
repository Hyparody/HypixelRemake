package net.hypixel.bedwars.gameevent;

import net.hypixel.bedwars.Bedwars;

public abstract class BedwarsGameEvent {

    public int countDown = 0;
    public String displayName;

    public BedwarsGameEvent(String displayName, int initialTimeTicks) {
        this.displayName = displayName;
        this.countDown = initialTimeTicks;
    }

    public abstract void apply(Bedwars game);
}
