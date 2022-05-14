package net.hypixel.player.levelling;

import net.hypixel.util.MathUtil;

public class HypixelLevel {
    private static final long BASE = 10000;
    private static final long GROWTH = 2500;

    private static final long HALF_GROWTH = GROWTH/2;

    private static final long REVERSE_PQ_PREFIX = -(BASE - HALF_GROWTH) / GROWTH;
    private static final long REVERSE_CONST = REVERSE_PQ_PREFIX * REVERSE_PQ_PREFIX;
    private static final double GROWTH_DIVIDES_2 = 2./GROWTH;

    public static float getExactLevel(long exp) {
        return getLevel(exp) + getPercentageToNextLevel(exp);
    }

    public static int getLevel(long exp) {
        return exp < 0 ? 1 : MathUtil.floorInt(1 + REVERSE_PQ_PREFIX + Math.sqrt(REVERSE_CONST + GROWTH_DIVIDES_2 * exp));
    }

    public static float getPercentageToNextLevel(long exp) {
        int lv = getLevel(exp);
        long x0 = getTotalExpToLevel(lv);
        return (float) (exp - x0) / (getTotalExpToLevel(lv+1) - x0);
    }

    public static long getTotalExpToLevel(float level) {
        int lv = MathUtil.floorInt(level);
        long x0 = getTotalExpToFullLevel(lv);
        if (level == lv) return x0;
        return (long) ((getTotalExpToFullLevel(lv+1) - x0) * (level - lv) + x0);
    }

    public static long getTotalExpToFullLevel(int level) {
        return (HALF_GROWTH * (level - 2) + BASE) * (level - 1);
    }

    public static long getExpFromLevelToNext(int level) {
        return level < 1 ? BASE : GROWTH * (level - 1) + BASE;
    }
}
