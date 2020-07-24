package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;

public class NoHungerEvent implements Listener {
    private Bedwars parent;

    public NoHungerEvent(Bedwars parent) {
        this.parent = parent;
        Bukkit.getPluginManager().registerEvents(this, parent);
    }

    @EventHandler
    public void onLoseHunger(FoodLevelChangeEvent e) {
        e.setCancelled(true);
        Player p = (Player) e.getEntity();
        p.setFoodLevel(20);
    }
}
