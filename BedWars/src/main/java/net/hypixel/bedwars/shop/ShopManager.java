package net.hypixel.bedwars.shop;

import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.gamemanager.teams.TeamManager;
import org.bukkit.Location;

import java.util.HashMap;
import java.util.Map;

@Getter
public class ShopManager {
    private Map<BedwarsTeam, BedwarsShop> shops = new HashMap<>();
    private Bedwars game;

    public ShopManager(Bedwars game) {
        this.game = game;
    }

    public void createShops(TeamManager<?, BedwarsTeam> teamManager) {
        destroyShops();
        teamManager.getTeams().forEach(t -> {
            shops.put(t, new BedwarsShop(game));
            Location loc = t.getItemShopLocation();
            shops.get(t).createEntity(loc.clone().add(0.5, 0, 0.5));
        });
    }

    public void destroyShops() {
        shops.forEach((t, s) -> s.despawnEntity());
    }

    public BedwarsShop getShop(BedwarsTeam team) {
        return this.shops.get(team);
    }

    public void update() {

    }
}
