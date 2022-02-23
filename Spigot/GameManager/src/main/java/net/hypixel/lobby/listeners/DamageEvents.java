package net.hypixel.lobby.listeners;

import net.hypixel.lobby.Lobby;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.event.entity.EntityDamageEvent;

public class DamageEvents {
    Lobby<?, ?> parent;

    public DamageEvents(Lobby<?, ?> lobby) {
        this.parent = lobby;
        EventSubscriptions.instance.subscribe(this, DamageEvents.class);
    }

    @EventSubscription
    public void onDamage(EntityDamageEvent ev) {
        ev.setCancelled(true); // TODO: Duels lobby arena ig
    }
}
