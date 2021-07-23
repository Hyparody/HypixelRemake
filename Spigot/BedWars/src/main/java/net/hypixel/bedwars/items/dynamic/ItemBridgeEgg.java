package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Egg;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.HashSet;
import java.util.Set;

public class ItemBridgeEgg extends DynamicItemHandler {
    private Bedwars game;

    Set<Egg> spawned = new HashSet<>();

    public ItemBridgeEgg() {
        super(new ItemBuilder(Material.EGG).setName("&bBridge Egg").build());

        Scheduler.scheduleSyncRepeatingTaskT(this::update, 2, 2);
    }

    @Override
    protected void onInit(Bedwars game) {
        this.game = game;
        spawned.clear();
    }

    @EventSubscription
    private void onClick(PlayerInteractEvent event) {
        if (game == null) return;

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;

        if (event.getPlayer().getInventory().getItemInMainHand() == null ||
                event.getPlayer().getInventory().getItemInMainHand().getType() != Material.EGG)
            return;

        BedwarsPlayer pl = game.getPlayerManager().getPlayer(event.getPlayer());

        Location loc = event.getPlayer().getLocation();
        Egg spawn = loc.getWorld().spawn(loc, Egg.class);
        spawn.setMetadata("team", new FixedMetadataValue(game, pl.getTeam().getTeamColor()));
        spawned.add(spawn);

        ItemStack stack = event.getPlayer().getInventory().getItemInMainHand();
        int am = stack.getAmount();
        if (am == 1) {
            stack = null;
        } else {
            stack.setAmount(am - 1);
        }
        event.getPlayer().getInventory().setItemInMainHand(stack);

        event.setCancelled(true);
    }


    public void update() {
        for (Egg snowball : spawned) {
            TeamColor color = (TeamColor) snowball.getMetadata("team").get(0).value();
            // TODO: Place blocks WHERE?
        }
    }

    // 234.1s &8[&{tc}■■■■■■■■■■&8]
}
