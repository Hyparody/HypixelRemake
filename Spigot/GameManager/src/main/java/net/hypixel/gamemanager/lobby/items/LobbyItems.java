package net.hypixel.gamemanager.lobby.items;

import net.hypixel.StaticConfig;
import net.hypixel.gamemanager.lobby.items.gamemenu.MenuGames;
import net.hypixel.gamemanager.lobby.items.lobbyselector.MenuLobbySelector;
import net.hypixel.gamemanager.lobby.items.profile.MenuProfile;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.math.NumberUtils;
import org.bukkit.Material;

public class LobbyItems {
    public static final LobbyItem LOBBY_COMPASS = new LobbyItem(
            "games_compass",
            new ItemBuilder(Material.COMPASS)
                    .setName("&aGame Menu &7(Right Click)")
                    .addLore("&7Right Click to open the Game Menu!")
                    .build()
    ).setAction(pl -> new MenuGames(pl).open(pl.getPlayer()));

    public static final LobbyItem PROFILE = new LobbyItem(
            "profile",
            pl -> new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3)
                    .setSkullOwner(pl.getPlayer())
                    .setName("&aMy Profile &7(Right Click)")
                    .addLore(
                            "&7Right-click to browse quests, view achievements,",
                            "&7activate Network Boosters and more!"
                    )
                    .build()
    ).setAction(player -> new MenuProfile(player).open(player.getPlayer()));

    public static final LobbyItem COLLECTIBLES = new LobbyItem(
            "collectibles",
            pl -> new ItemBuilder(Material.TRAPPED_CHEST)
                    .setName("&aCollectibles &7(Right Click)")
                    .addLore(
                            "&7Mystery Dust: &b" + NumberUtils.formatFull(pl.getMysteryDust()),
                            "",
                            "&7Collect fun cosmetic items! Get new",
                            "&7items by opening &bMystery Boxes&7 or",
                            "&7hitting milestone rewards. Some can also",
                            "&7be crafted using &bMystery Dust&7.",
                            "",
                            "&bMystery Dust&7 can be earned by",
                            "&7opening &bMystery Boxes&7.",
                            "",
                            "&7You can support the " + StaticConfig.serverName + " server by",
                            "&7buying &bMystery Boxes&7 on our store.",
                            "",
                            "&e" + StaticConfig.serverStoreFull
                    )
                    .build()
    ).setAction(pl -> {
    }); // TODO

    public static final LobbyItem VISIBILITY = new LobbyItem(
            "visibility",
            pl -> new ItemBuilder(Material.INK_SACK, 1, (byte) (pl.visibility ? 10 : 8))
                    .setName("&fPlayers: " + (pl.visibility ? "&aVisible" : "&cHidden") + "&7 (Right Click)")
                    .addLore("&7Right-click to toggle player visibility!")
                    .build()
    ).setAction(pl -> {
    }); // TODO

    public static final LobbyItem LOBBY_SELECTOR = new LobbyItem(
            "lobby_selector",
            new ItemBuilder(Material.NETHER_STAR)
                    .setName("&aLobby Selector &7(Right Click)")
                    .addLore(
                            "&7Right-click to switch between different lobbies!",
                            "&7Use this to stay with your friends."
                    )
                    .build()
    ).setAction(pl -> new MenuLobbySelector(pl).open(pl.getPlayer()));
}
