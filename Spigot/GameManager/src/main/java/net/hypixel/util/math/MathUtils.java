package net.hypixel.util.math;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class MathUtils {
    private static Random random = ThreadLocalRandom.current();
    private static List<PowerSum> powerSums = new ArrayList<>();

    /**
     * Random instance used for all random utility methods in this class
     */
    private static Random rand = ThreadLocalRandom.current();

    /**
     * Generate a random integer between min and max
     *
     * @param min Minimum value
     * @param max Maxmimum value
     * @return Random integer between min and max
     */
    public static int random(int min, int max) {
        return rand.nextInt((max - min) + 1) + min;
    }


    /**
     * Generate a random double between min and max
     *
     * @param min Minimum value
     * @param max Maxmimum value
     * @return Random double between min and max
     */
    public static double random(double min, double max) {
        return rand.nextDouble() * (max - min) + min;
    }

    /**
     * Round a number randomly, probability of rounding up is the decimal of the number
     *
     * @param i Number
     * @return Rounded number
     */
    public static int roundRand(double i) {
        int am = (int) Math.floor(i);
        double ret = i - am;
        if (ret >= random(0.0, 1.0)) {
            am++;
        }
        return am;
    }

    /**
     * Check whether a random number [0, max] is within range [0, i]
     *
     * @param i   Value
     * @param max Maximum
     * @return {@code true} if the condition is satisfied
     */
    public static boolean isRandom(double i, double max) {
        if (i >= max) {
            return true;
        }
        return (i >= random(0.0, max));
    }

    /**
     * Round a value to a certain amount of decimal places
     *
     * @param val    Number
     * @param places Decimal places
     * @return Rounded number
     */
    public static double round(double val, int places) {
        double qq = Math.pow(10, places);
        return Math.round(val * qq) / qq;
    }

    public static int clampLoop(int i, int min, int max) {
        if (i < min) {
            return clampLoop(i + 1 + max - min, min, max);
        }
        if (i > max) {
            return clampLoop(i - 1 - max + min, min, max);
        }
        return i;
    }

    /**
     * Generate a low-weighted random integer between min and max
     *
     * @param min    Minimum
     * @param max    Maximum
     * @param weight Weight
     * @return Low-weighted random integer
     */
    public static int lowWeightedInt(int min, int max, double weight) {
        return (int) (weightedDoubleInternal(weight) * (max - min) + min);
    }

    /**
     * Generate a high-weighted random integer between min and max
     *
     * @param min    Minimum
     * @param max    Maximum
     * @param weight Weight
     * @return High-weighted random integer
     */
    public static int highWeightedInt(int min, int max, double weight) {
        return (int) ((1 - weightedDoubleInternal(weight)) * (max - min) + min);
    }

    /**
     * Generate a low-weighted random double between min and max
     *
     * @param min    Minimum
     * @param max    Maximum
     * @param weight Weight
     * @return Low-weighted random double
     */
    public static double lowWeightedDouble(double min, double max, double weight) {
        return weightedDoubleInternal(weight) * (max - min) + min;
    }

    /**
     * Generate a weighted double
     *
     * @param weight Weight
     * @return Weighted double
     */
    private static double weightedDoubleInternal(double weight) {
        double wi = weight + 1;
        if (weight < 0) {
            wi = 1/(-weight + 1);
        }
        double d = rand.nextDouble();
        return Math.pow(d, wi);
    }

    /**
     * Series approximation of the Lambert W function (product log function)
     *
     * @param z Number
     * @return W(z)
     */
    public static double lw(double z) {
        double S = 0.0;
        for (int n = 1; n <= 100; n++) {
            double Se = S * StrictMath.pow(StrictMath.E, S);
            double S1e = (S + 1) *
                    StrictMath.pow(StrictMath.E, S);
            double PRECISION = 1E-12;
            if (PRECISION > StrictMath.abs((z - Se) / S1e)) {
                return S;
            }
            S -= (Se - z) / (S1e - (S + 2) * (Se - z) / (2 * S + 2));
        }
        return S;
    }

    public static double sumGeo(double a, double r, int n) {
        return a * (1 - Math.pow(r, n)) / (1 - r);
    }

    public static double sumSumGeo(double a, double r, int n) {
        return a * (n - sumGeo(r, r, n)) / (1 - r);
    }

    public static double avg(double[] nums) {
        int size = nums.length;
        double avg = 0;
        for (int i = 0; i < size; i++) {
            avg += (nums[i] - avg) / (i + 1);
        }
        return avg;
    }

    public static double avg(int[] nums) {
        int size = nums.length;
        double avg = 0;
        for (int i = 0; i < size; i++) {
            avg += (nums[i] - avg) / (i + 1);
        }
        return avg;
    }

    public static double stdDev(double[] nums) {
        double avg = avg(nums);
        double[] dev = new double[nums.length];
        for (int i = 0; i < nums.length; i++) {
            double d = nums[i] - avg;
            dev[i] = d * d;
        }
        return Math.sqrt(avg(dev));
    }

    static {
        powerSums.add((n) -> n);
        powerSums.add((n) -> (long) n * (n + 1) / 2);
        powerSums.add((n) -> (long) n * (n + 1) * (2L * n + 1) / 6);
        powerSums.add((n) -> (long) n * n * (n + 1) * (n + 1) / 4);
    }

    public static long powerSum(int power, int n) {
        if (powerSums.size() <= power) {
            throw new IllegalArgumentException("Unhandled power sum: " + n);
        }
        return powerSums.get(power).sum(n);
    }

    public interface PowerSum {
        long sum(int n);
    }


    public static int randInt(int min, int max) {
        return (int) (random.nextDouble() * (max - min) + min);
    }

    public static double rand(double min, double max) {
        return random.nextDouble() * (max - min) + min;
    }
}
