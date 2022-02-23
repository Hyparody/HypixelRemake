package net.hypixel.bedwars.items.dynamic;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.explosion.Explosion;
import net.hypixel.util.entities.PlayerMetaValue;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ItemFireball extends DynamicItemHandler {
    private static final Set<Material> unbreakable = new HashSet<>();
    static {
        unbreakable.add(Material.BED_BLOCK);
        unbreakable.add(Material.ENDER_STONE);
        unbreakable.add(Material.STAINED_GLASS);
    }

    Set<UUID> fired = new HashSet<>();

    public ItemFireball() {
        super(new ItemBuilder(Material.FIREBALL).setName("&fFireball").build());
    }

    @Override
    protected void onInit(Bedwars game) {
        fired.clear();
    }

    @EventSubscription
    private void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;

        if (event.getPlayer().getInventory().getItemInMainHand() == null ||
                event.getPlayer().getInventory().getItemInMainHand().getType() != Material.FIREBALL)
            return;

        Fireball fireball = (Fireball) event.getPlayer().getWorld()
                .spawnEntity(event.getPlayer().getEyeLocation().add(event.getPlayer().getLocation().getDirection().multiply(0.5)), EntityType.FIREBALL);

        fireball.setIsIncendiary(false);
        fireball.setShooter(event.getPlayer());
        fireball.setVelocity(event.getPlayer().getLocation().getDirection());
        fireball.setMetadata("shooter", new PlayerMetaValue(game, game.getPlayerManager().getPlayer(event.getPlayer().getUniqueId())));
        fired.add(fireball.getUniqueId());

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
    private void onImpact(ExplosionPrimeEvent event) {
        if (fired.remove(event.getEntity().getUniqueId())) {
            event.setCancelled(true);

            // TODO: Fireballs does way too much damage
            System.out.println("Running explosion with radius: " + event.getRadius());
            Explosion explosion = Explosion.builder()
                    .source(event.getEntity())
                    .location(event.getEntity().getLocation())
                    .size(event.getRadius())
                    .allowBreak((b) -> b.hasMetadata("breakable") && !unbreakable.contains(b.getType()) || b.getType() == Material.AIR)
                    .doKb(true)
                    .build();

            explosion.run();

//            Explosion.create(event.getEntity().getLocation(), event.getRadius() * 2.4,
//                    (b) -> b.hasMetadata("breakable") && !unbreakable.contains(b.getType()) || b.getType() == Material.AIR);
//            event.getEntity().getWorld().spawnParticle(Particle.EXPLOSION_HUGE, event.getEntity().getLocation(), 1);
//
//            event.getEntity().getLocation().getWorld().getNearbyEntities(event.getEntity().getLocation(), 10, 10, 10).forEach(e -> {
//                if (e == event.getEntity())
//                    return;
//
//                if (e instanceof Player) {
//                    //Damage entity
//                    ((Player) e).damage(Math.max(0, 6 - e.getLocation().distance(event.getEntity().getLocation())));
//
//                    PlayerMetaValue value = (PlayerMetaValue) event.getEntity().getMetadata("shooter").get(0);
//
//                    //Set damager
//                    if (value != null) {
//                        BedwarsPlayer p = game.getPlayerManager().getPlayer(e.getUniqueId());
//                        if (p != null && value.getPlayer() != null) {
//                            p.setLastDamager(value.getPlayer());
//                        }
//                    }
//                }
//
//                //Apply knockback
//                Vector newVel = e.getVelocity()
//                        .add(e.getLocation()
//                                .subtract(event.getEntity().getLocation())
//                                .toVector()
//                                .normalize()
//                                .multiply(Math.max(0, 1.4 - (0.22 * e.getLocation().distance(event.getEntity().getLocation()))))).add(new Vector(0, 0.1, 0));
//                if (!Double.isInfinite(newVel.getX()))
//                    e.setVelocity(newVel);
//            });
        }
    }
}
