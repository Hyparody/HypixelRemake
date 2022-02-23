package net.hypixel.lobby.lobbies.main;

import net.hypixel.lobby.map.LobbyMapData;
import net.hypixel.gamemanager.map.creator.MapUtil;
import net.hypixel.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.World;

public class MainLobbyMapData extends LobbyMapData {
    public Location trailerNPC;

    @Override
    protected void init(World world, int mapHeight) {
        super.init(world, mapHeight);

        MapUtil.initLocation(trailerNPC, world, mapHeight);
        this.trailerNPC = LocationUtil.faceYaw(this.trailerNPC, this.spawn);
    }
}
