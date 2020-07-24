package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.metadata.FixedMetadataValue;


public class BlockEvents implements Listener {
    private Bedwars parent;

    public BlockEvents(Bedwars parent) {
        this.parent = parent;
        Bukkit.getPluginManager().registerEvents(this, parent);
    }

    @EventHandler
    public void onTNT(BlockExplodeEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent e){
        Block b = e.getBlock();
        b.setMetadata("breakable", new FixedMetadataValue(parent, ""));
        if(b.getType() == Material.TNT) {
            b.setType(Material.AIR);
            e.getPlayer().getWorld().spawnEntity(b.getLocation(), EntityType.PRIMED_TNT);
        }
    }
}
