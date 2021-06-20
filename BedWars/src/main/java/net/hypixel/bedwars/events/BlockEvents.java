package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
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
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    public void onBlockBreak(BlockBreakEvent e) {
        if (e.getPlayer().getGameMode() != GameMode.SURVIVAL) {
            return;
        }
        if (e.getBlock().getType() == Material.BED_BLOCK) {
            parent.getTeamManager().getTeams().forEach(team -> {
                if (team.getBed().blockBroken(e.getBlock().getLocation())) {
                    parent.broadcast("&" + team.getTeamColor().getColorChar() + "This &7bed was broken by " + e.getPlayer().getName());
                    // TODO: Message that you broke the bed
                    // TODO: Increment bed broken count in stats
                    // TODO: Make stats lol
                }
            });
        }
        if (!e.getBlock().hasMetadata("breakable")) {
            e.setCancelled(true);
        }
    }

    @EventSubscription
    public void onEntityExplode(EntityExplodeEvent e) {
        List<Material> unbreakable = new ArrayList<>();
        unbreakable.add(Material.BED_BLOCK);
        if (e.getEntityType() == EntityType.FIREBALL) {
            unbreakable.add(Material.ENDER_STONE);
        }
        e.blockList().removeIf(
                b -> unbreakable.contains(b.getType())
                        || !b.hasMetadata("breakable")
        );
    }

    @EventSubscription
    public void onBlockPlace(BlockPlaceEvent e) {
        Block b = e.getBlock();
        b.setMetadata("breakable", new FixedMetadataValue(parent, "true"));
        if (b.getType() == Material.TNT) {
            b.setType(Material.AIR);
            Location l = new Location(b.getLocation().getWorld(), b.getX(), b.getY(), b.getZ());
            e.getPlayer().getWorld().spawnEntity(l.add(0.5, 0, 0.5), EntityType.PRIMED_TNT);

        }
    }
}
