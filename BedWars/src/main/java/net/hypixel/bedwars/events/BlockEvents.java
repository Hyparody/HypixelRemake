package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;

import java.util.ArrayList;
import java.util.List;

public class BlockEvents implements Listener {
    private Bedwars parent;

    public BlockEvents(Bedwars parent) {
        this.parent = parent;
        Bukkit.getPluginManager().registerEvents(this, parent);
    }

    @EventHandler
    public void onBlockbreak(BlockBreakEvent e) {
        if (e.getPlayer().getGameMode() != GameMode.SURVIVAL) {
            return;
        }
        List<MetadataValue> meta = e.getBlock().getMetadata("breakable");
        if (meta == null || meta.isEmpty()) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onTNT(BlockExplodeEvent e) {
        e.setCancelled(true);
    }
    @EventHandler
    public void tntHandler(EntityExplodeEvent e) {
        List<Block> toremove = new ArrayList<>();
        for(Block b : e.blockList()) {
            if(b.getType() == Material.BED_BLOCK) {
                toremove.add(b);
                continue;
            }
            if(!b.hasMetadata("breakable")) {
                toremove.add(b);
                continue;
            }

        }

        for(Block b2 : toremove) {
            e.blockList().remove(b2);
        }

    }
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent e) {

        Block b = e.getBlock();
        b.setMetadata("breakable", new FixedMetadataValue(parent, "true"));
        if (b.getType() == Material.TNT) {
            b.setType(Material.AIR);
            Location l = new Location(b.getLocation().getWorld(), b.getX(), b.getY(),b.getZ());
            e.getPlayer().getWorld().spawnEntity(l, EntityType.PRIMED_TNT);

        }
    }
}
