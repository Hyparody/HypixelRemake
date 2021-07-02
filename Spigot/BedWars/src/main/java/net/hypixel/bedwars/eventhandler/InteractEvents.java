package net.hypixel.bedwars.eventhandler;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.event.Listener;

public class InteractEvents implements Listener {
    private Bedwars parent;

    public InteractEvents(Bedwars parent) {
        this.parent = parent;
        EventSubscriptions.instance.subscribe(this);
    }
}
