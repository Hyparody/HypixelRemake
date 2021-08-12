package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.RayMarchUtils;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.tasks.Scheduler;
import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Egg;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.BlockVector;
import org.bukkit.util.Vector;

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
        spawn.setMetadata("lastLocation", new FixedMetadataValue(game, loc.toVector()));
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
        for (Egg egg : spawned) {
            TeamColor color = (TeamColor) egg.getMetadata("team").get(0).value();
            Vector vector = (Vector) egg.getMetadata("lastLocation").get(0).value();
            BlockVector blockVector = egg.getLocation().toVector().toBlockVector();

            RayMarchUtils.preciseRayMarch(
                    vector,
                    egg.getLocation().toVector().subtract(vector),
                    10,
                    (v) -> {
                        egg.getWorld().getBlockAt(v.getBlockX(), v.getBlockY(), v.getBlockZ())
                                .setTypeIdAndData(Material.WOOL.getId(), color.getDyeColor().getWoolData(), true);
                        return v.toBlockVector().equals(blockVector);
                    });
        }
    }
}
