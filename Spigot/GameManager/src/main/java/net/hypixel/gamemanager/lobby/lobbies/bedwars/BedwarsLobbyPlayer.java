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

    public int getKills() {
        return getStats("Bedwars").getOrSet("kills_bedwars", 0);
    }
    public int getFinalKills() {
        return getStats("Bedwars").getOrSet("final_kills_bedwars", 0);
    }
    public int getTotalKills() {
        return getKills() + getFinalKills();
    }

    public int getWins() {
        return getStats("Bedwars").getOrSet("wins_bedwars", 0);
    }

    public int getBoxes() {
        return getStats("Bedwars").getOrSet("bedwars_boxes", 0);
    }
    public int getChristmasBoxes() {
        return getStats("Bedwars").getOrSet("bedwars_christmas_boxes", 0);
    }
    public int getEasterBoxes() {
        return getStats("Bedwars").getOrSet("bedwars_easter_boxes", 0);
    }
    public int getHalloweenBoxes() {
        return getStats("Bedwars").getOrSet("bedwars_halloween_boxes", 0);
    }

    public int getTotalBoxes() {
        return getBoxes() + getChristmasBoxes() + getEasterBoxes() + getHalloweenBoxes();
    }
}
