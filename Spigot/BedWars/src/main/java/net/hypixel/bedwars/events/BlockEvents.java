package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.metadata.FixedMetadataValue;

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

        BedwarsPlayer bedwarsPlayer = parent.getPlayerManager().getPlayer(e.getPlayer().getUniqueId());
        if(bedwarsPlayer == null) {
            e.setCancelled(true);
            return;
        }

        if (e.getBlock().getType() == Material.BED_BLOCK) {
            e.setCancelled(true);
            parent.getTeamManager().getTeams().forEach(team -> {
                if (team.getBed().blockBroken(e.getBlock().getLocation(), bedwarsPlayer)) {
                    parent.broadcast("&" + team.getTeamColor().getColorChar() + "This &7bed was broken by " + e.getPlayer().getName());
                    // TODO: Message that you broke the bed
                    // TODO: Increment bed broken count in stats
                    // TODO: Make stats lol
                }
            });
            return;
        }
        if (!breakable(e.getBlock())) {
            bedwarsPlayer.sendMessage("&cYou can only break blocks placed by a player!");
            e.setCancelled(true);
        }
    }

    @EventSubscription
    public void onEntityExplode(EntityExplodeEvent e) {
        List<Material> unbreakable = new ArrayList<>();
        unbreakable.add(Material.BED_BLOCK);
        unbreakable.add(Material.STAINED_GLASS);
        if (e.getEntityType() == EntityType.FIREBALL) {
            unbreakable.add(Material.ENDER_STONE);
        }
        e.blockList().removeIf(
                b -> unbreakable.contains(b.getType())
                        || !breakable(b)
        );
    }

    @EventSubscription
    public void onBlockPlace(BlockPlaceEvent e) {
        Block b = e.getBlock();
        b.setMetadata("breakable", new FixedMetadataValue(parent, "true"));
    }

    private boolean breakable(Block bl) {
        return bl.hasMetadata("breakable");
    }
}
