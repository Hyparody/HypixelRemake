package net.hypixel.bedwars.teams;

import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.teams.trap.TeamTrap;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.util.TextUtils;
import net.hypixel.util.collections.pairs.Pair;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class BedwarsTeam extends Team<BedwarsPlayer, Bedwars> {
    private Map<TeamUpgradeType, Integer> teamUpgrades = new HashMap<>();
    private List<Pair<TeamTrap, BedwarsPlayer>> traps = new ArrayList<>();
    private int updateNum = 0;
    private TeamBed bed;

    public BedwarsTeam(Bedwars bedwars, int maxSize, TeamColor teamColor) {
        super(bedwars, maxSize, teamColor);

        //Set all team upgrades to 0
        for (TeamUpgradeType value : TeamUpgradeType.values()) {
            teamUpgrades.put(value, 0);
        }
    }

    public void update() {
        updateNum++;
        if (updateNum % 10 == 0) {
            for (Map.Entry<TeamUpgradeType, Integer> entry : teamUpgrades.entrySet()) {
                TeamUpgradeType upgrade = entry.getKey();
                int level = entry.getValue();

                //Call the applier of the team upgrade
                try {
                    upgrade.getApplier().accept(this, level);
                } catch (Exception e) {
                    new RuntimeException("Could not run team upgrade applier.", e).printStackTrace();
                }
            }
        }
    }

    private Location addWorldToLocation(Location location) {
        Location loc = location.clone();
        loc.setWorld(getGame().getMapManager().getWorld().getBukkitWorld());
        return loc;
    }

    /**
     * Get the spawn location of this team
     */
    public Location getSpawnLocation() {
        return addWorldToLocation(getGame().getMapManager().getLoadedMapData().getTeamInfos().get(getTeamColor()).getSpawnPoint());
    }

    /**
     * Get the location of this team's item shop
     */
    public Location getItemShopLocation() {
        return addWorldToLocation(getGame().getMapManager().getLoadedMapData().getTeamInfos().get(getTeamColor()).getItemShop());
    }

    /**
     * Get the representation of the bed of this team
     */
    public TeamBed getBed() {
        if (bed == null) {
            bed = new TeamBed(this);
        }
        return bed;
    }

    public boolean isEmpty() {
        return getPlayers().isEmpty() || getPlayers().stream().noneMatch(GamePlayer::isOnline);
    }

    /**
     * Called when the bed is broken
     */
    public void bedBroken() {
        for (BedwarsPlayer pl : getPlayers()) {
            if (!pl.isOnline()) {
                pl.setState(BedwarsPlayer.PlayerState.DEAD);
            }
        }
        if (isEmpty()) {
            eliminate();
        }
    }

    /**
     * Eliminate this team
     */
    public void eliminate() {
        getGame().broadcast("\n&f&lTEAM ELIMINATED > &" + getTeamColor().getColorChar() + getTeamColor().getName() + " Team&c has been eliminated!\n&7 ");
    }

    /**
     * Get the location of this team's team shop
     */
    public Location getTeamShopLocation() {
        return addWorldToLocation(getGame().getMapManager().getLoadedMapData().getTeamInfos().get(getTeamColor()).getTeamShop());
    }

    public void broadcastTitle(String title, String subtitle) {
        String title2 = TextUtils.color(title);
        String subtitle2 = TextUtils.color(subtitle);
        getPlayers().forEach(p -> {
            if (p.isOnline()) {
                p.getPlayer().sendTitle(title2, subtitle2, 20, 60, 20);
            }
        });
    }

    public void broadcast(String message) {
        String message2 = TextUtils.color(message);
        getPlayers().forEach(p -> {
            if (p.isOnline()) {
                p.getPlayer().sendMessage(message2);
            }
        });
    }
}
