package net.hypixel.gamemanager.lobby.lobbies.bedwars;

import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.player.levelling.BedwarsLevel;
import org.bukkit.entity.Player;

public class BedwarsLobbyPlayer extends LobbyPlayer<BedwarsLobby> {
    public BedwarsLobbyPlayer(Player player, BedwarsLobby parent) {
        super(player, parent);
    }

    public long getBedwarsExp() {
        return getStats("Bedwars").getOrSet("Experience", 0L);
    }
    public int getBedwarsLevel() {
        return BedwarsLevel.getLevelForExp(getBedwarsExp());
    }
    public BedwarsLevel.BedwarsPrestige getBedwarsPrestige() {
        return BedwarsLevel.getPrestigeForExp(getBedwarsExp());
    }

    public int getCoins() {
        return getStats("Bedwars").getOrSet("coins", 0);
    }
}
