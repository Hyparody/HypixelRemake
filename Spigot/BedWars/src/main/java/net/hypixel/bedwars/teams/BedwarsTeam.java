package net.hypixel.bedwars.teams;

import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.HypixelPlayer;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.gamemanager.teams.TeamColor;
import org.bukkit.Location;

import java.util.HashMap;
import java.util.Map;

@Getter
public class BedwarsTeam extends Team<BedwarsPlayer, Bedwars> {
    private Map<TeamUpgradeType, Integer> teamUpgrades = new HashMap<>();
    private TeamBed bed;

    public BedwarsTeam(Bedwars bedwars, int maxSize, TeamColor teamColor) {
        super(bedwars, maxSize, teamColor);

        //Set all team upgrades to 0
        for (TeamUpgradeType value : TeamUpgradeType.values()) {
            teamUpgrades.put(value, 0);
        }
    }

    private Location addWorldToLocation(Location location) {
        Location loc = location.clone();
        loc.setWorld(getGame().getMapManager().getWorld().getBukkitWorld());
        return loc;
    }
    
    public Location getSpawnLocation() {
        return addWorldToLocation(getGame().getMapManager().getLoadedMapData().getTeamInfos().get(getTeamColor()).getSpawnPoint());
    }

    public Location getItemShopLocation() {
        return addWorldToLocation(getGame().getMapManager().getLoadedMapData().getTeamInfos().get(getTeamColor()).getItemShop());
    }

    public TeamBed getBed() {
        if (bed == null) {
            bed = new TeamBed(this);
        }
        return bed;
    }

    public boolean isEmpty() {
        return getPlayers().isEmpty() || getPlayers().stream().noneMatch(HypixelPlayer::isOnline);
    }

    public void bedBroken() {
        if (isEmpty()) {
            eliminate();
        }
    }

    public void eliminate() {
        getGame().broadcast("&f&lTEAM ELIMINATED > &" + getTeamColor().getColorChar() + getTeamColor().getName() + " Team&c has been eliminated!");
    }

    public Location getTeamShopLocation() {
        return addWorldToLocation(getGame().getMapManager().getLoadedMapData().getTeamInfos().get(getTeamColor()).getTeamShop());
    }

    public void broadcastTitle(String title, String subtitle) {
        getPlayers().forEach(p -> {
            if(p.isOnline()) {
                p.getPlayer().sendTitle(title, subtitle);
            }
        });
    }

    public void broadcast(String message) {
        getPlayers().forEach(p -> {
            if(p.isOnline()) {
                p.getPlayer().sendMessage(message);
            }
        });
    }
}
