package net.hypixel.network.base.game;

import net.hypixel.network.util.Registry;

public class GameTypes {

    public static final Registry<String, GameType> REGISTRY = new Registry<>();

    public static final GameType BED_WARS = REGISTRY.register("bed_wars",
            new GameType("Bed Wars", new GameMode("bed_wars_four_four", "4v4v4v4")));
}
