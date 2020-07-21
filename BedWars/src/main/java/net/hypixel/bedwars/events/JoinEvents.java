package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinEvents implements Listener {
    private Bedwars parent;

    public JoinEvents(Bedwars parent) {
        this.parent = parent;
        Bukkit.getPluginManager().registerEvents(this, parent);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        parent.joinPlayer(event.getPlayer());
    }
}
