package net.hypixel.bedwars.teams;

import lombok.Getter;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.map.BedwarsMapData;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Bed;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

public class TeamBed {
    private BedwarsTeam parent;
    private Location bed;            // Foot location
    private Location headLocation;   // Head location
    private BlockFace bedDirection;  // Direction

    @Getter
    private boolean broken = false;

    public TeamBed(BedwarsTeam parent) {
        this.parent = parent;
        BedwarsMapData.TeamMapData dat = parent.getGame().getMapManager().getLoadedMapData().getTeamInfos().get(parent.getTeamColor());
        this.bed = dat.getBed().clone();
        this.bed.setWorld(parent.getGame().getMapManager().getWorld().getBukkitWorld());
        this.bedDirection = dat.getBedDirection();
        this.headLocation = bed.add(bedDirection.getModX(), 0, bedDirection.getModZ());
    }

    // Place the bed
    public void place() {
        byte dat = (byte) ((bedDirection.ordinal() + 2) & 4);
        Block bl = bed.getBlock();
        bl.setType(Material.BED_BLOCK, false);
        bl.setData(dat);
        Bed bed = (Bed) bl.getState();
        bed.setColor(parent.getTeamColor().getDyeColor());

        Block head = bl.getRelative(bedDirection);
        head.setType(Material.BED_BLOCK, false);
        head.setData((byte) (8 + dat));
        //Bed bed2 = (Bed) head.getState();
        //bed2.setColor(parent.getTeamColor().getDyeColor());

        broken = false;
    }

    public boolean blockBroken(Location loc, BedwarsPlayer player) {
        if ((loc.equals(bed) || loc.equals(headLocation)) && (player == null || !player.getTeam().equals(parent))) {
            forceBreak();
            return true;
        }
        return false;
    }

    public void forceBreak() {
        bed.getBlock().getDrops().clear();
        bed.getBlock().setType(Material.AIR);
        headLocation.getBlock().getDrops().clear();
        headLocation.getBlock().setType(Material.AIR);
        broken = true;
        parent.bedBroken();
    }
}
