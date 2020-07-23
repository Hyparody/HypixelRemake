package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;

public class TNTEvents implements Listener {
    private Bedwars parent;

    public TNTEvents(Bedwars parent) {
        this.parent = parent;
        Bukkit.getPluginManager().registerEvents(this, parent);
    }

    @EventHandler
    public void onTNT(BlockExplodeEvent e) {
        e.setCancelled(true);
    }
}
