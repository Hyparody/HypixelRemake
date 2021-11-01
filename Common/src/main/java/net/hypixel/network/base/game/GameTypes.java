package net.hypixel.network.base.game;

import net.hypixel.network.util.Registry;

public class GameTypes {
    public static final Registry<String, GameType> REGISTRY = new Registry<>();

    public static final GameType BEDWARS = REGISTRY.register("bedwars",
            new GameType("bedwars", "Bed Wars",
                    new GameMode("bedwars_eight_one", "Solo").maxPartySize(1),
                    new GameMode("bedwars_eight_two", "Doubles").maxPartySize(2),
                    new GameMode("bedwars_four_three", "3v3v3v3").maxPartySize(3),
                    new GameMode("bedwars_four_four", "4v4v4v4").maxPartySize(4),
                    new GameMode("bedwars_two_four", "4v4").maxPartySize(4)
                    // TODO: Dreams modes
            ));

    public static final GameType MAP_EDIT = REGISTRY.register("map_edit",
            new GameType("map_edit", "Map Edit")
    );
}
