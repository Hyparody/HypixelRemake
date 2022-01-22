package net.hypixel.player.levelling;

import lombok.AllArgsConstructor;
import net.ultragrav.chat.formatting.TextColor;

public class BedwarsLevel {
    @AllArgsConstructor
    public enum BedwarsPrestige {
        NONE("None", TextColor.GRAY),
        IRON("Iron", TextColor.WHITE),
        GOLD("Gold", TextColor.GOLD),
        DIAMOND("Diamond", TextColor.AQUA),
        EMERALD("Emerald", TextColor.DARK_GREEN),
        SAPPHIRE("Sapphire", TextColor.DARK_AQUA),
        RUBY("Ruby", TextColor.DARK_RED),
        CRYSTAL("Crystal", TextColor.LIGHT_PURPLE),
        OPAL("Opal", TextColor.BLUE),
        AMETHYST("Amethyst", TextColor.DARK_PURPLE),
        RAINBOW("Rainbow", TextColor.WHITE);

        public final String name;
        public final TextColor color;
    }

    private static final int EASY_LEVELS = 4;
    private static final long EASY_LEVELS_XP = 7000;
    private static final long XP_PER_PRESTIGE = 96*5000 + EASY_LEVELS_XP;

    private static final int LEVELS_PER_PRESTIGE = 100;

    public static BedwarsPrestige getPrestigeForExp(long exp) {
        return getPrestigeForLevel(getLevelForExp(exp));
    }

    public static BedwarsPrestige getPrestigeForLevel(int level) {
        return BedwarsPrestige.values()[Math.min(level / LEVELS_PER_PRESTIGE, BedwarsPrestige.values().length - 1)];
    }

    public static int getLevelForExp(long exp) {
        int prestiges = (int) (exp / XP_PER_PRESTIGE);
        int level = prestiges * LEVELS_PER_PRESTIGE;

        long expWithoutPrestiges = exp - prestiges * XP_PER_PRESTIGE;
        for (int i = 1; i <= EASY_LEVELS; i++) {
            long expForEasyLevel = getExpForLevel(i);
            if (expWithoutPrestiges < expForEasyLevel) break;
            level++;
            expWithoutPrestiges -= expForEasyLevel;
        }
        level += expWithoutPrestiges / 5000;

        return level;
    }

    public static long getTotalExpForLevel(int level) {
        long exp = XP_PER_PRESTIGE * (level / LEVELS_PER_PRESTIGE);

        int rem = level % LEVELS_PER_PRESTIGE;

        for (int i = 1; i <= Math.min(EASY_LEVELS, rem); i++)
            exp += getExpForLevel(i);

        if (rem > EASY_LEVELS)
            exp += (rem - EASY_LEVELS) * 5000;

        return exp;
    }

    public static long getExpForLevel(int level) {
        int respectedLevel = getLevelRespectingPrestige(level);
        if (respectedLevel > EASY_LEVELS) return 5000;

        return switch (respectedLevel) {
            case 1 -> 500;
            case 2 -> 1000;
            case 3 -> 2000;
            case 4 -> 3500;
            default -> 5000;
        };
    }

    public static int getLevelRespectingPrestige(int level) {
        if (level > BedwarsPrestige.RAINBOW.ordinal() * LEVELS_PER_PRESTIGE) {
            return level - BedwarsPrestige.RAINBOW.ordinal() * LEVELS_PER_PRESTIGE;
        } else {
            return level % LEVELS_PER_PRESTIGE;
        }
    }
}
