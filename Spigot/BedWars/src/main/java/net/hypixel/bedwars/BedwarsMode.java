package net.hypixel.bedwars;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.network.base.game.GameMode;

@Getter
@AllArgsConstructor
public enum BedwarsMode {
    BEDWARS_EIGHT_ONE(8, 1),
    BEDWARS_EIGHT_TWO(8, 2),
    BEDWARS_FOUR_THREE(4, 3),
    BEDWARS_FOUR_FOUR(4, 4),
    BEDWARS_TWO_FOUR(2, 4);

    private int teams;
    private int teamSize;

    public static BedwarsMode fromGameMode(GameMode mode) {
        return valueOf(mode.dbName.toUpperCase());
    }
}
