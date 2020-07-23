package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.items.NBTUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

public class EditPlaceFeatureEvent implements Listener {
    private Bedwars parent;
    public EditPlaceFeatureEvent(Bedwars parent) {
        this.parent = parent;
        Bukkit.getPluginManager().registerEvents(this, parent);
    }
    @EventHandler
    public void onPlaceFeature(BlockPlaceEvent event){
        Player player = event.getPlayer();
        if(NBTUtils.getString(player.getInventory().getItemInMainHand(), "editItem") == null) { return; }
        if(NBTUtils.getString(player.getInventory().getItemInMainHand(), "editItem").equals("features")){
            event.setCancelled(true);
            Location location = event.getBlock().getLocation();
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BELL, 10, 1);
            location.getWorld().strikeLightningEffect(location);
            // Open the GUI
        }
    }
}
