package net.hypixel.bedwars.events;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.plugin.Plugin;

public class NoHungerEvent implements Listener {
    public static Plugin plugin;

    @EventHandler
    public void onLoseHunger(FoodLevelChangeEvent e) {
        if (e.getEntity() instanceof org.bukkit.entity.Player)
            e.setCancelled(true);
    }
}
