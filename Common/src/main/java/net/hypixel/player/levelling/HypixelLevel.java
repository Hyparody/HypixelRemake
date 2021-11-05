package net.hypixel.player.levelling;

public class HypixelLevel {
    public static int levelFromExp(long exp) {
        return (int) Math.floor(Math.sqrt(exp / 1250. + 12.25) - 2.5);
    }

    public static long expFromLevel(int level) {
        return 1250L * level * level + 8750L * level;
    }
}
