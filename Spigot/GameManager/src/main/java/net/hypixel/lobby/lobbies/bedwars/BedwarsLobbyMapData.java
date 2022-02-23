package net.hypixel.lobby.lobbies.bedwars;

import net.hypixel.lobby.map.LobbyMapData;
import org.bukkit.World;

public class BedwarsLobbyMapData extends LobbyMapData {
    @Override
    protected void init(World world, int mapHeight) {
        super.init(world, mapHeight);

//        MapUtil.initLocation(trailerNPC, world, mapHeight);
//        this.trailerNPC = LocationUtil.faceYaw(this.trailerNPC, this.spawn);
    }
}
