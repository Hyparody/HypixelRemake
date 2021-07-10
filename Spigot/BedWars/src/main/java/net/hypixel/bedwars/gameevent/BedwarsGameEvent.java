package net.hypixel.bedwars.gameevent;

import net.hypixel.bedwars.Bedwars;

/**
 * An event during the bedwars game
 * Usually changes generator speed,
 * Other events include bed gone and sudden death
 */
public abstract class BedwarsGameEvent {
    public int countDown = 0;
    public String displayName;

    public BedwarsGameEvent(String displayName, int initialTimeTicks) {
        this.displayName = displayName;
        this.countDown = initialTimeTicks;
    }

    public abstract void apply(Bedwars game);
}
