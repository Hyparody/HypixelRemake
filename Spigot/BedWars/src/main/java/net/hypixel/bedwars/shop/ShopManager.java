package net.hypixel.bedwars.shop;

import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.gamemanager.game.GameModule;
import net.hypixel.gamemanager.teams.TeamManager;
import org.bukkit.Location;

import java.util.HashMap;
import java.util.Map;

@Getter
public class ShopManager extends GameModule {
    private Map<BedwarsTeam, BedwarsShop> itemShops = new HashMap<>();
    private Map<BedwarsTeam, BedwarsTeamShop> teamShops = new HashMap<>();
    private Bedwars game;

    public ShopManager(Bedwars game) {
        this.game = game;
    }


    /**
     * Creates the shops for each team.
     */
    public void createShops() {
        TeamManager<?, BedwarsTeam> teamManager = game.getTeamManager();
        destroyShops();
        teamManager.getTeams().forEach(t -> {
            itemShops.put(t, new BedwarsShop(game));
            teamShops.put(t, new BedwarsTeamShop(game, t));

            Location loc = t.getItemShopLocation();
            itemShops.get(t).createEntity(loc.clone().add(0.5, 0, 0.5));

            loc = t.getTeamShopLocation();
            teamShops.get(t).createEntity(loc.clone().add(0.5, 0, 0.5));
        });
    }

    public void destroyShops() {
        itemShops.forEach((t, s) -> s.despawnEntity());
        teamShops.forEach((t, s) -> s.despawnEntity());
        itemShops.clear();
        teamShops.clear();
    }

    public BedwarsShop getItemShop(BedwarsTeam team) {
        return this.itemShops.get(team);
    }

    public BedwarsTeamShop getTeamShop(BedwarsTeam team) {
        return this.teamShops.get(team);
    }

    public void update() {

    }

    @Override
    public void enable() {
        createShops();
    }

    @Override
    public void disable() {
        destroyShops();
    }
}
