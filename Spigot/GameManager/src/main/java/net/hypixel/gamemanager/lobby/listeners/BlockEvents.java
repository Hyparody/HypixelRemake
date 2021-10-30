package net.hypixel.gamemanager.lobby.listeners;

import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.GameMode;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockEvents {
    Lobby<?, ?> parent;

    public BlockEvents(Lobby<?, ?> lobby) {
        this.parent = lobby;
        EventSubscriptions.instance.subscribe(this, BlockEvents.class);
    }

    @EventSubscription
    public void onBreak(BlockBreakEvent ev) {
        if (ev.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        ev.setCancelled(true);
    }
    @EventSubscription
    public void onBreak(BlockPlaceEvent ev) {
        if (ev.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        ev.setCancelled(true);
    }
}
