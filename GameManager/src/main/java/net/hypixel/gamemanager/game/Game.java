package net.hypixel.gamemanager.game;

import lombok.Getter;
import net.hypixel.gamemanager.HypixelPlayer;
import net.hypixel.gamemanager.PlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

@Getter
public abstract class Game<T extends HypixelPlayer> extends JavaPlugin {
    private PlayerManager<T> playerManager;

    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onLogin(AsyncPlayerPreLoginEvent e) {
                if (!canLogin(e.getUniqueId())) {
                    e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, "");
                }
            }

            @EventHandler
            public void onJoin(PlayerJoinEvent e) {
                if (canJoin(e.getPlayer())) {
                    playerManager.addPlayer(createPlayer(e.getPlayer()));
                }
            }
        }, this);
        enable();
    }

    public void onDisable() {

    }

    public abstract T createPlayer(Player player);

    public abstract boolean canLogin(UUID id);

    public abstract boolean canJoin(Player player);

    public abstract void enable();
}
