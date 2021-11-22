package net.hypixel.bedwars.teams;

import lombok.Getter;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Bed;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

public class TeamBed {
    private BedwarsTeam parent;
    @Getter
    private Location location;            // Foot location
    private Location headLocation;   // Head location
    private BlockFace bedDirection;  // Direction

    @Getter
    private boolean broken = false;

    public TeamBed(BedwarsTeam parent) {
        this.parent = parent;
        BedwarsMapData.TeamMapData dat = parent.getGame().getMapManager().getData().getTeamInfos().get(parent.getTeamColor());
        this.location = dat.getBed().clone();
        this.location.setWorld(parent.getGame().getMapManager().getWorld().getBukkitWorld());
        this.bedDirection = dat.getBedDirection();
        this.headLocation = location.clone().add(bedDirection.getModX(), 0, bedDirection.getModZ());
    }

    // Place the bed
    public void place() {
        byte dat = (byte) ((bedDirection.ordinal() + 2) & 3);
        Block bl = location.getBlock();
        bl.setType(Material.BED_BLOCK, false);
        bl.setData(dat);
        Bed bed = (Bed) bl.getState();
        bed.setColor(parent.getTeamColor().getDyeColor());

        Block head = bl.getRelative(bedDirection);
        head.setType(Material.BED_BLOCK, false);
        head.setData((byte) (8 + dat));
        Bed bed2 = (Bed) head.getState();
        bed2.setColor(parent.getTeamColor().getDyeColor());

        broken = false;
    }

    public boolean blockBroken(Location loc, BedwarsPlayer player) {
        if (!(LocationUtil.blockEquals(loc, location) || LocationUtil.blockEquals(loc, headLocation))) return false;
        if (player != null && player.getTeam().equals(parent)) {
            player.sendMessage("&cYou can't destroy your own bed!");
            return false;
        }
        forceBreak();
        return true;
    }

    public void forceBreak() {
        location.getBlock().setType(Material.AIR, false);
        headLocation.getBlock().setType(Material.AIR, false);
        broken = true;
        parent.bedBroken();
    }
}
