package net.hypixel.bedwars.gameevent;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.generator.Generator;
import net.hypixel.bedwars.map.BedwarsMapData;

//TODO rename?
public class BedwarsGameEventDiamondII extends BedwarsGameEvent {
    public BedwarsGameEventDiamondII() {
        super("&bDiamond II", 6 * 60 * 20);
    }

    @Override
    public void apply(Bedwars game) {
        game.getGeneratorManager().getGenerators().forEach(g -> {
            if(g instanceof Generator) {
                Generator generator = (Generator) g;
                if(generator.getData().getType() == BedwarsMapData.GeneratorType.DIAMOND) {
                    generator.getData().setSpawnDelay(generator.getData().getSpawnDelay()/2); //TODO idk the correct modifier
                }
            }
        });
        game.broadcast("&dDiamond II&7 was activated!"); //TODO ???
    }
}
