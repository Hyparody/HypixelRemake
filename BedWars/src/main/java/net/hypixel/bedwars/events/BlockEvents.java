package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.metadata.FixedMetadataValue;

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

        if (e.getBlock().getType() == Material.BED_BLOCK || e.getBlock().getType() == Material.BED) {
            parent.getTeamManager().getTeams().forEach(team -> {
                if (team.getBed().blockBroken(e.getBlock().getLocation(), bedwarsPlayer)) {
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
    public void onBlockPlace(BlockPlaceEvent e) {
        Block b = e.getBlock();
        b.setMetadata("breakable", new FixedMetadataValue(parent, "true"));
    }
}
