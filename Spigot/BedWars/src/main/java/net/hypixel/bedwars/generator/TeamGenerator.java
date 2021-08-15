package net.hypixel.bedwars.generator;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.event.BedwarsGeneratorSpawnItemEvent;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.bedwars.teams.TeamUpgradeType;
import net.hypixel.util.events.EventSubscriptions;
import net.ultragrav.serializer.GravSerializer;

import java.net.ServerSocket;

public class TeamGenerator extends AbstractGenerator<BedwarsMapData.TeamGeneratorData> {

    public static final int ENTITY_CAP = 64;

    public int ticker = 0;
    public TeamGenerator(Bedwars game, BedwarsMapData.TeamGeneratorData data) {
        super(game, data);
    }


    @Override
    public void update() {
        ticker++;

        BedwarsTeam team = getGame().getTeamManager().byColor(getData().getTeam());
        int forgeLevel = team.getTeamUpgrades().get(TeamUpgradeType.FORGE);

        for (BedwarsMapData.GeneratorData g : getData().getSubGens()) {

            int spawnDelay = g.getSpawnDelay();
            if (forgeLevel == 1) {
                spawnDelay /= 1.5;
            } else if (forgeLevel == 2) {
                spawnDelay /= 2;
            } else if (forgeLevel == 4) {
                spawnDelay /= 3;
            }

            if (ticker % spawnDelay == 0) {
                g.setLocation(getData().getLocation());

                //Check if theres a lot of entities on the generator, then spawn if there isn't too many
                if(getGenerationLocation().getWorld().getNearbyEntities(getGenerationLocation(), 1, 1, 1).size() < ENTITY_CAP) {

                    BedwarsGeneratorSpawnItemEvent event = new BedwarsGeneratorSpawnItemEvent(this);
                    EventSubscriptions.instance.publish(event);

                    g.generate(getGenerationLocation());
                }
            }
        }
    }

    @Override
    public void serialize(GravSerializer serializer) {
        getData().serialize(serializer);
    }

    public static TeamGenerator deserialize(GravSerializer serializer, Bedwars game) {
        return new TeamGenerator(game, BedwarsMapData.TeamGeneratorData.deserialize(serializer));
    }
}
