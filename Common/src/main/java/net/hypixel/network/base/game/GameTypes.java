package net.hypixel.network.base.game;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.util.Registry;

public class GameTypes {
    public static final Registry<String, GameType> REGISTRY = new Registry<>();

    public static final GameType BED_WARS = REGISTRY.register("BED_WARS",
            new GameType("bed_wars","Bed Wars", new GameMode("bed_wars_four_four", "4v4v4v4")));
}
