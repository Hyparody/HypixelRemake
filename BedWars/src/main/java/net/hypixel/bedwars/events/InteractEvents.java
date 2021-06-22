package net.hypixel.bedwars.events;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.gamemanager.HypixelPlayer;
import net.hypixel.util.entities.PlayerMetaValue;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class InteractEvents implements Listener {
    private Bedwars parent;

    public InteractEvents(Bedwars parent) {
        this.parent = parent;
        EventSubscriptions.instance.subscribe(this);
    }

    @EventSubscription
    public void onRightClick(PlayerInteractEvent event) {
        Player pl = event.getPlayer();
        HypixelPlayer hypl = parent.getPlayerManager().getPlayer(pl);

        ItemStack it = event.getItem();
        if (it == null) return;
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (it.getType() == Material.FIREBALL) {
                // TODO: Cooldown between throws
                it.setAmount(it.getAmount() - 1);

                Fireball fb = pl.getWorld().spawn(pl.getEyeLocation().add(pl.getLocation().getDirection().normalize().multiply(1.7)), Fireball.class);
                fb.setVelocity(pl.getLocation().getDirection());
                fb.setMetadata("shooter", new PlayerMetaValue(parent, hypl));
                fb.setIsIncendiary(false);
                fb.setYield(3); // TODO: Tweak, note: hypixel fireballs do about 200 blocks of kb
            }
        }
    }
}
