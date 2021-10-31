package net.hypixel.gamemanager.lobby.listeners;

import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatEvent<T extends GamePlayer> {
    Lobby<T, ?> parent;

    public ChatEvent(Lobby<T, ?> lobby) {
        this.parent = lobby;
        EventSubscriptions.instance.subscribe(this, ChatEvent.class);
    }

    @EventSubscription
    public void onChat(AsyncPlayerChatEvent ev) {
        T player = parent.getPlayerManager().getPlayer(ev.getPlayer());
        if (player == null) {
            ev.setCancelled(true);
            System.out.println("Error while getting LobbyPlayer for chat message.");
            return;
        }

        ev.setFormat(parent.formatChat(player, ev.getMessage()));
    }
}
