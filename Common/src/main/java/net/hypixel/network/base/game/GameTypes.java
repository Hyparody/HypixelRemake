package net.hypixel.network.base.game;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.util.Registry;

public class GameTypes {
    public static final Registry<String, GameType> REGISTRY = new Registry<>();

    public static final GameType BED_WARS = REGISTRY.register("BEDWARS",
            new GameType("bedwars","Bed Wars",
                    new GameMode("bedwars_eight_one", "Solo"),
                    new GameMode("bedwars_eight_two", "Doubles"),
                    new GameMode("bedwars_four_three", "3v3v3v3"),
                    new GameMode("bedwars_four_four", "4v4v4v4"),
                    new GameMode("bedwars_two_four", "4v4")
                    // TODO: Dreams modes
            ));
}
