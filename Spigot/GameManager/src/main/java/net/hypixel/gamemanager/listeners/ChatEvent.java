package net.hypixel.gamemanager.listeners;

import net.hypixel.gamemanager.BaseServer;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatEvent<T extends GamePlayer> {
    BaseServer<T> parent;

    public ChatEvent(BaseServer<T> server) {
        this.parent = server;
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

        ev.setCancelled(true);
        parent.doChat(player, ev.getMessage());
    }
}
