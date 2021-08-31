package net.hypixel.bedwars.generator;

import lombok.Getter;
import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.gamemanager.game.GameModule;
import net.hypixel.network.base.game.GameState;

import java.util.ArrayList;
import java.util.List;

public class GeneratorManager extends GameModule {

    public final Bedwars game;

    @Getter
    private final List<AbstractGenerator<?>> generators = new ArrayList<>();

    public GeneratorManager(Bedwars game) {
        this.game = game;
    }

    public void addGenerator(AbstractGenerator<?> generator) {
        generators.add(generator);
    }

    /**
     * Initializes the generators for the map.
     *
     * @param data the map data
     */
    public void initGenerators(BedwarsMapData data) {
        destroyGenerators();
        data.getGenerators().forEach(generatorData -> {
            if (generatorData instanceof BedwarsMapData.TeamGeneratorData) {
                addGenerator(new TeamGenerator(game, (BedwarsMapData.TeamGeneratorData) generatorData));
            } else if (generatorData instanceof BedwarsMapData.GeneratorData) {
                addGenerator(new Generator(game, (BedwarsMapData.GeneratorData) generatorData));
            }
        });
    }

    public void update() {
        if (game.getGameState() != GameState.GAME)
            return;
        generators.forEach(AbstractGenerator::update);
    }

    /**
     * Calls createStand() on all generators
     */
    public void spawnGenerators() {
        generators.forEach((g) -> {
            if (g instanceof Generator) {
                ((Generator) g).createStand();
            }
        });
    }

    /**
     * Calls despawnStand() on all generators
     */
    public void destroyGenerators() {
        generators.forEach((g) -> {
            if (g instanceof Generator) {
                ((Generator) g).despawnStand();
            }
        });
        generators.clear();
    }

    @Override
    public void enable() {
        initGenerators(game.getMapManager().getLoadedMapData());
        spawnGenerators();
    }

    @Override
    public void disable() {
        destroyGenerators();
    }
}
