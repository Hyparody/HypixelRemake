package net.hypixel.util;

import org.bukkit.Bukkit;
import org.bukkit.util.Vector;

import java.util.function.Function;

public class RayMarchUtils {
    private static enum Direction {
        X, Y, Z;

        public static Direction mainDir(Vector vec) {
            double longest = Math.abs(vec.getX());
            Direction dir = X;

            if (Math.abs(vec.getY()) > longest) {
                longest = Math.abs(vec.getY());
                dir = Y;
            }
            if (Math.abs(vec.getZ()) > longest) {
                longest = Math.abs(vec.getZ());
                dir = Z;
            }
            return dir;
        }

        public double getPrimary(Vector vec) {
            switch (this) {
                case X:
                    return vec.getX();
                case Y:
                    return vec.getY();
                case Z:
                    return vec.getZ();
            }
            throw new IllegalStateException("Enum isn't one of the enum constants.... stab me");
        }
        public double getSecondary(Vector vec) {
            switch (this) {
                case X:
                    return vec.getY();
                case Y:
                    return vec.getZ();
                case Z:
                    return vec.getX();
            }
            throw new IllegalStateException("Enum isn't one of the enum constants.... stab me");
        }
        public double getTertiary(Vector vec) {
            switch (this) {
                case X:
                    return vec.getZ();
                case Y:
                    return vec.getX();
                case Z:
                    return vec.getY();
            }
            throw new IllegalStateException("Enum isn't one of the enum constants.... stab me");
        }
    }

    /**
     * Precisely ray-march along a vector, making sure to catch all blocks in between
     * Function is guaranteed to be called in the order the blocks are hit;
     *
     * @param start     Start location
     * @param direction Direction to march in
     * @param max       Maximum marching distance
     * @param func      Function to handle the marched blocks (returning true stops the raymarch)
     */
    public static void preciseRayMarch(Vector start, Vector direction, double max, Function<Vector, Boolean> func) {
        double marchingSpeed = 0.333333f;
        preciseRayMarch(marchingSpeed, start, direction, max, func);
    }

    /**
     * March along a ray, stopping when the given function returns true.
     *
     * @param marchingSpeed The speed at which to march along the ray
     * @param start         The starting point of the ray
     * @param direction     The direction of the ray
     * @param max           The maximum distance to march
     * @param func          The function to call when a block is reached
     */
    public static void preciseRayMarch(double marchingSpeed, Vector start, Vector direction, double max, Function<Vector, Boolean> func) {
        int maxI = (int) (max / marchingSpeed);

        Vector marchVector = direction.normalize().multiply(marchingSpeed);
        Direction dir = Direction.mainDir(marchVector);
        Bukkit.broadcastMessage("Marching direction: " + dir);

        Vector current = start.clone();
        Vector lastBlock = getBlock(current);

        for (int i = 0; i <= maxI; i++) {
            Vector nextP = current.clone().add(marchVector);
            Bukkit.broadcastMessage("March (" + current + ") -> (" + nextP + ")");
            if (checkSubmarch(current, nextP, dir)) {
                // TODO
            }
            if (!lastBlock.equals(getBlock(nextP))) {
                if (func.apply(lastBlock)) {
                    return;
                }
            }
            current = nextP;
        }
    }

    private static boolean checkSubmarch(Vector curr, Vector next, Direction dir) {
        return (Math.floor(dir.getSecondary(next)) - Math.floor(dir.getSecondary(curr)) == 0)
                || (Math.floor(dir.getTertiary(next)) - Math.floor(dir.getTertiary(curr)) == 0);
    }

    private static Vector getBlock(Vector v) {
        return new Vector(v.getBlockX(), v.getBlockY(), v.getBlockZ());
    }
}
