package net.hypixel.gamemanager.teams;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TeamColor {
    RED(0xFF0000),
    BLUE(0x0000FF),
    GREEN(0x00FF00),
    YELLOW(0x000000);

    private final int armorColor;
}
