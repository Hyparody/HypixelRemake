package net.hypixel.gamemanager.teams;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.DyeColor;

@Getter
@AllArgsConstructor
public enum TeamColor {
    RED("Red", 0xFF0000, 'c', DyeColor.RED),
    BLUE("Blue", 0x0000FF, '9', DyeColor.BLUE),
    GREEN("Green", 0x008000, 'a', DyeColor.GREEN),
    YELLOW("Yellow", 0xFFFF00, 'e', DyeColor.YELLOW),
    AQUA("Aqua", 0x00FFFF, 'b', DyeColor.LIGHT_BLUE),
    WHITE("White", 0x000000, 'f', DyeColor.WHITE), // TODO
    PINK("Pink", 0x000000, 'd', DyeColor.PINK), // TODO
    GRAY("Gray", 0x808080, '8', DyeColor.GRAY);

    private final String name;
    private final int armorColor;
    private final char colorChar;
    private final DyeColor dyeColor;
}
