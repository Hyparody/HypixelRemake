package net.hypixel.gamemanager.teams;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TeamColor {
    RED(0xFF0000, 'c'),
    BLUE(0x0000FF, '5'),
    GREEN(0x008000, 'a'),
    YELLOW(0xFFFF00, 'e'),
    AQUA(0x00FFFF, 'b'),
    WHITE(0x000000, 'f'),
    PINK(0x000000, 'd'),
    GRAY(0x808080, '8');

    private final int armorColor;
    private final char colorChar;
}
