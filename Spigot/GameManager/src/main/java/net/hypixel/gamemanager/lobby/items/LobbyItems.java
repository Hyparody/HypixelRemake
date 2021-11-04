package net.hypixel.gamemanager.lobby.items;

import net.hypixel.util.items.ItemBuilder;
import org.bukkit.Material;

public class LobbyItems {
    public static final LobbyItem LOBBY_COMPASS = new LobbyItem(
            "games_compass",
            new ItemBuilder(Material.COMPASS)
                    .setName("&aGame Menu &7(Right Click)")
                    .addLore("&7Right Click to open the Game Menu!")
                    .build()
    ).setAction((player) -> {
        //TODO menu
    });
}
