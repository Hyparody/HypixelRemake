package net.hypixel.bedwars.eventhandler;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.message.KillMessages;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.metadata.FixedMetadataValue;

public class BlockEvents {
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
        if (bedwarsPlayer == null) {
            e.setCancelled(true);
            return;
        }

        if (e.getBlock().getType() == Material.BED_BLOCK) {
            e.setCancelled(true);
            parent.getTeamManager().getTeams().forEach(team -> {
                if (team.getBed().blockBroken(e.getBlock().getLocation(), bedwarsPlayer)) {
                    KillMessages.MessageSet messages = bedwarsPlayer.getMessages();
                    String message = messages.getMessage(KillMessages.KillMessageType.BED_DESTROY, "&" + team.getTeamColor().getColorChar() + team.getTeamColor().getName() + " Bed", e.getPlayer().getName(), false);

                    bedwarsPlayer.stats.bedsBroken.set(bedwarsPlayer.stats.bedsBroken.get() + 1);

                    parent.broadcast("&f&lBED DESTRUCTION > " + message);
                    for (BedwarsPlayer bpl : parent.getPlayerManager().getPlayers()) {
                        if (team.getPlayers().contains(bpl)) {
                            bpl.getPlayer().playSound(bpl.getPlayer().getLocation(), Sound.ENTITY_WITHER_DEATH, 1.0f, 1.0f);
                        } else {
                            bpl.getPlayer().playSound(bpl.getPlayer().getLocation(), Sound.ENTITY_ENDERDRAGON_GROWL, 1.0f, 1.0f);
                        }
                    }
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
    public void onBlockPlace(BlockPlaceEvent e) {
        Block b = e.getBlock();
        b.setMetadata("breakable", new FixedMetadataValue(parent, "true"));
    }

    private boolean breakable(Block bl) {
        return bl.hasMetadata("breakable");
    }
}
