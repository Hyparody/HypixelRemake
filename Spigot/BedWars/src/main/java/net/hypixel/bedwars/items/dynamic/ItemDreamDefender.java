package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.TextUtils;
import net.hypixel.util.collections.pairs.Triplet;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class ItemDreamDefender extends DynamicItemHandler {
    private Bedwars game;

    Set<Triplet<BedwarsPlayer, IronGolem, ArmorStand>> spawned = new HashSet<>();

    public ItemDreamDefender() {
        super(new ItemBuilder(Material.MONSTER_EGG, 1, (byte) 99).setName("&cDream Defender").build()); // TODO: Change name color with team???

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
                event.getPlayer().getInventory().getItemInMainHand().getType() != Material.MONSTER_EGG)
            return;

        BedwarsPlayer pl = game.getPlayerManager().getPlayer(event.getPlayer());
        ChatColor col = pl.getTeam().getTeamColor().getChatColor();

        TextUtils.send(event.getPlayer(), "&aYour creature will fight for you for 240.0 seconds!");

        Location loc = event.getPlayer().getLocation();
        IronGolem spawn = loc.getWorld().spawn(loc, IronGolem.class);

        ArmorStand stand = loc.getWorld().spawn(loc, ArmorStand.class);
        spawn.addPassenger(stand);
        stand.setCustomName(col + "240.0s §8[" + col +
                TextUtils.progressBar(10, 1, 1, col.getChar(), '7', '■') +
                "§8]");
        stand.setCustomNameVisible(true);
        stand.setVisible(false);
        stand.setMarker(true); // This works, right?

        spawned.add(new Triplet<>(pl, spawn, stand));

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
        Iterator<Triplet<BedwarsPlayer, IronGolem, ArmorStand>> iterator = spawned.iterator();
        while (iterator.hasNext()) {
            Triplet<BedwarsPlayer, IronGolem, ArmorStand> pair = iterator.next();

            BedwarsPlayer pl = pair.getA();
            IronGolem golem = pair.getB();
            ArmorStand stand = pair.getC();

            if (golem == null || golem.isDead()) {
                stand.remove();
                iterator.remove();
                continue;
            }

            char col = golem.getCustomName().charAt(1);
            double max = golem.getMaxHealth();
            double secs = 240d - golem.getTicksLived() / 20d;
            stand.setCustomName("§" + col + secs + "s §8[§" + col +
                    TextUtils.progressBar(10, max, golem.getHealth(), col, '7', '■') +
                    "§8]");

            if (golem.getTarget() == null) {
                for (Entity ent : golem.getNearbyEntities(5, 5, 5)) {
                    if (!(ent instanceof Player)) continue;
                    BedwarsPlayer bpl = game.getPlayerManager().getPlayer((Player) ent);
                    if (bpl.getTeam() != pl.getTeam()) {
                        golem.setTarget((Player) ent);
                        break;
                    }
                }
            }
        }
    }
}
