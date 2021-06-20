package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;

public class NoHungerEvent implements Listener {
    private Bedwars parent;

    public NoHungerEvent(Bedwars parent) {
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
