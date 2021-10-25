package net.hypixel.bedwars.map;

import net.hypixel.gamemanager.map.creator.MapDataPoint;
import net.hypixel.gamemanager.map.creator.MapParser;
import net.hypixel.gamemanager.teams.TeamColor;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses a bedwars map from a schematic
 */
public class BedwarsMapParser extends MapParser<BedwarsMapData> {
    private List<BedwarsMapData.GeneratorData> teamSubGens = new ArrayList<>();

    /**
     * Create a BedwarsMapParser
     */
    public BedwarsMapParser(String name) {
        super(new BedwarsMapData(name));
    }

    @Override
    public void preHandle(MapDataPoint dataPoint) {
        // Team sub gens to be used for this map
        // These must be loaded first in order for team gens
        // to be correctly loaded.
        if ("teamsubgen".equals(dataPoint.getLines()[0])) {
            BedwarsMapData.GeneratorType type = BedwarsMapData.GeneratorType.valueOf(dataPoint.getLines()[1]);
            int spawnDelay = Integer.parseInt(dataPoint.getLines()[2]);
            teamSubGens.add(new BedwarsMapData.GeneratorData(type, spawnDelay));
        }
    }

    @Override
    public void handle(MapDataPoint dataPoint) {
        String type = dataPoint.getLines()[0];
        if ("gen".equals(type)) {
            BedwarsMapData.GeneratorType gentype = BedwarsMapData.GeneratorType.valueOf(dataPoint.getLines()[1]);
            int genSpawnDelay = Integer.parseInt(dataPoint.getLines()[2]);
            AbstractGeneratorData gen = new BedwarsMapData.GeneratorData(gentype, genSpawnDelay);
            gen.setLocation(dataPoint.getBukkitLocation());
            getMapData().getGenerators().add(gen);
        } else if ("teamgen".equals(type)) {
            TeamColor team = TeamColor.valueOf(dataPoint.getLines()[1]);
            List<BedwarsMapData.GeneratorData> clonesTeamSubGens = new ArrayList<>();
            for (BedwarsMapData.GeneratorData gd : teamSubGens) {
                clonesTeamSubGens.add(new BedwarsMapData.GeneratorData(gd.getType(), gd.getSpawnDelay()));
            }
            AbstractGeneratorData gen = new BedwarsMapData.TeamGeneratorData(team, clonesTeamSubGens);
            gen.setLocation(dataPoint.getBukkitLocation());
            getMapData().getGenerators().add(gen);
        } else if ("bed".equals(dataPoint.getLines()[0])) {
            TeamColor color = TeamColor.valueOf(dataPoint.getLines()[1]);
            if (!getMapData().getTeamInfos().containsKey(color)) {
                getMapData().getTeamInfos().put(color, new BedwarsMapData.TeamMapData());
            }
            getMapData().getTeamInfos().get(color).setBed(dataPoint.getBukkitLocation());
            getMapData().getTeamInfos().get(color).setBedDirection(dataPoint.getBlockFace());
        } else if ("spawn".equals(dataPoint.getLines()[0])) {
            TeamColor color = TeamColor.valueOf(dataPoint.getLines()[1]);
            if (!getMapData().getTeamInfos().containsKey(color)) {
                getMapData().getTeamInfos().put(color, new BedwarsMapData.TeamMapData());
            }
            getMapData().getTeamInfos().get(color).setSpawnPoint(dataPoint.getBukkitLocationOffset(3));
        } else if ("itemshop".equals(dataPoint.getLines()[0])) {
            TeamColor color = TeamColor.valueOf(dataPoint.getLines()[1]);
            if (!getMapData().getTeamInfos().containsKey(color)) {
                getMapData().getTeamInfos().put(color, new BedwarsMapData.TeamMapData());
            }
            getMapData().getTeamInfos().get(color).setItemShop(dataPoint.getBukkitLocationOffset(3));
        } else if ("teamshop".equals(dataPoint.getLines()[0])) {
            TeamColor color = TeamColor.valueOf(dataPoint.getLines()[1]);
            if (!getMapData().getTeamInfos().containsKey(color)) {
                getMapData().getTeamInfos().put(color, new BedwarsMapData.TeamMapData());
            }
            getMapData().getTeamInfos().get(color).setTeamShop(dataPoint.getBukkitLocationOffset(3));
        }
    }
}
