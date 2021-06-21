package net.hypixel.bedwars.generator;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.ultragrav.serializer.GravSerializer;

public class TeamGenerator extends AbstractGenerator<BedwarsMapData.TeamGeneratorData> {

    public int ticker = 0;
    public TeamGenerator(Bedwars game, BedwarsMapData.TeamGeneratorData data) {
        super(game, data);
    }


    @Override
    public void update() {
        ticker++;
        for (BedwarsMapData.GeneratorData g : getData().getSubGens()) {
            if (ticker % g.getSpawnDelay() == 0) {
                g.setLocation(getData().getLocation());
                g.generate(getGenerationLocation());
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
