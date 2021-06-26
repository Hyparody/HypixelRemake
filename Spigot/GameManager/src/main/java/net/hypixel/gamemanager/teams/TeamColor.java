package net.hypixel.gamemanager.teams;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

@Getter
@AllArgsConstructor
public enum TeamColor {
    RED("Red", 0xFF0000, ChatColor.RED, DyeColor.RED),
    BLUE("Blue", 0x0000FF, ChatColor.BLUE, DyeColor.BLUE),
    GREEN("Green", 0x008000, ChatColor.GREEN, DyeColor.GREEN),
    YELLOW("Yellow", 0xFFFF00, ChatColor.YELLOW, DyeColor.YELLOW),
    AQUA("Aqua", 0x00FFFF, ChatColor.AQUA, DyeColor.LIGHT_BLUE),
    WHITE("White", 0xFFFFFF, ChatColor.WHITE, DyeColor.WHITE),
    PINK("Pink", 0x800080, ChatColor.LIGHT_PURPLE, DyeColor.PINK),
    GRAY("Gray", 0x808080, ChatColor.DARK_GRAY, DyeColor.GRAY);

    private final String name;
    private final int armorColor;
    private final ChatColor chatColor;
    private final DyeColor dyeColor;

    public char getColorChar() {
        return chatColor.getChar();
    }
}
