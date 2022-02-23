package net.hypixel.lobby.listeners;

import net.hypixel.lobby.Lobby;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.FoodLevelChangeEvent;

public class NoHungerEvent {
    private Lobby<?, ?> parent;

    public NoHungerEvent(Lobby<?, ?> parent) {
        this.parent = parent;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    public void onLoseHunger(FoodLevelChangeEvent e) {
        e.setCancelled(true);
        Player p = (Player) e.getEntity();
        p.setFoodLevel(20);
    }
}
