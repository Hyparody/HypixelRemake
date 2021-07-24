package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.TextUtils;
import net.hypixel.util.collections.pairs.Triplet;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.HashSet;
import java.util.Set;

public class ItemBedBug extends DynamicItemHandler {
    private Bedwars game;

    Set<Triplet<BedwarsPlayer, Silverfish, ArmorStand>> spawned = new HashSet<>();

    public ItemBedBug() {
        super(new ItemBuilder(Material.MONSTER_EGG, 1, (byte) 99).setName("&aBedbug").build()); // TODO: Change name color with team???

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

        Location loc = event.getPlayer().getLocation();
        Snowball spawn = loc.getWorld().spawn(loc, Snowball.class);
        spawn.setMetadata("player", new FixedMetadataValue(game, pl));
        spawn.setMetadata("bedbug", new FixedMetadataValue(game, null));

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

    @EventSubscription
    public void onProject(ProjectileHitEvent ev) {
        if (!(ev.getEntity() instanceof Snowball)) return;
        if (!ev.getEntity().hasMetadata("bedbug")) return;
        BedwarsPlayer player = (BedwarsPlayer) ev.getEntity().getMetadata("player").get(0).value();
        TeamColor color = player.getTeam().getTeamColor();

        player.sendMessage("&aYour creature will fight for you for 15.0 seconds!"); // TODO: Check time
        Location loc = ev.getEntity().getLocation();
        Silverfish silverfish = loc.getWorld().spawn(loc, Silverfish.class);
        silverfish.setMetadata("player", new FixedMetadataValue(game, player));
        silverfish.setCustomName(color.getChatColor() + color.getName() + " Silverfish"); // TODO: Make sure this is the name
        ArmorStand stand = loc.getWorld().spawn(loc, ArmorStand.class);
        stand.setCustomName("§8[" + color.getChatColor() +
                TextUtils.progressBar(5, 1, 1, color.getChatColor().getChar(), '7', '■') +
                        "§8]");

        spawned.add(new Triplet<>(player, silverfish, stand));
    }

    public void update() {
        for (Triplet<BedwarsPlayer, Silverfish, ArmorStand> pair : spawned) {
            BedwarsPlayer pl = pair.getA();
            Silverfish silverfish = pair.getB();
            char col = silverfish.getCustomName().charAt(1);
            double max = silverfish.getMaxHealth();
            pair.getC().setCustomName("§8[§" + col +
                    TextUtils.progressBar(5, max, silverfish.getHealth(), col, '7', '■') +
                    "§8]");

            // TODO: Maybe target less often to avoid lag (or make this more efficient)
            if (silverfish.getTarget() == null || silverfish.getTarget().getLocation().distanceSquared(silverfish.getLocation()) > 15 * 15) {
                for (Entity ent : silverfish.getNearbyEntities(5, 5, 5)) {
                    if (!(ent instanceof Player)) continue;
                    BedwarsPlayer bpl = game.getPlayerManager().getPlayer((Player) ent);
                    if (bpl.getTeam() != pl.getTeam()) {
                        silverfish.setTarget((Player) ent);
                        break;
                    }
                }
            }
        }
    }

    // 234.1s &8[&{tc}■■■■■■■■■■&8]
}
