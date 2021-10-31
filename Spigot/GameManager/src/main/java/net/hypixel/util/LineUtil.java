package net.hypixel.util;

import net.ultragrav.utils.IntVector3D;
import net.ultragrav.utils.Vector3D;

import java.util.function.Function;

public class LineUtil {
    /**
     * Get a line supercover including corner marches
     *
     * @param start         Start point
     * @param end           End point
     * @param pointConsumer Point consumer (return true to stop marching)
     * @return Final position
     */
    public static IntVector3D lineSupercover(IntVector3D start, IntVector3D end, Function<IntVector3D, Boolean> pointConsumer) {
        Vector3D p5 = new Vector3D(0.5, 0.5, 0.5);

        IntVector3D d = end.subtract(start);
        IntVector3D n = new IntVector3D(Math.abs(d.getX()), Math.abs(d.getY()), Math.abs(d.getZ()));
        IntVector3D sign = new IntVector3D(d.getX() > 0 ? 1 : -1, d.getY() > 0 ? 1 : -1, d.getZ() > 0 ? 1 : -1);

        IntVector3D p = start;

        if (pointConsumer.apply(p)) return p;

        IntVector3D i = IntVector3D.ZERO;

        while (i.getX() < n.getX() || i.getY() < n.getY() || i.getZ() < n.getZ()) {
            int dir = getAntiDominantDirection(p5.add(i.getX(), i.getY(), i.getZ()).divide(n.getX(), n.getY(), n.getZ()));
            p = addComponentO(p, dir, sign);
            i = addComponent(i, dir, 1);
            if (pointConsumer.apply(p)) return p;
        }
        return p;
    }

    /**
     * Get the dominant direction of a vector
     *
     * @param vec Vector
     * @return Dominant direction
     */
    private static int getDominantDirection(Vector3D vec) {
        int dir = 0;
        double max = vec.getX();
        if (vec.getY() > max) {
            max = vec.getY();
            dir = 1;
        }
        if (vec.getZ() > max) {
            dir = 2;
        }
        return dir;
    }

    private static int getAntiDominantDirection(Vector3D vec) {
        int dir = 0;
        double min = vec.getX();
        if (vec.getY() < min) {
            min = vec.getY();
            dir = 1;
        }
        if (vec.getZ() < min) {
            dir = 2;
        }
        return dir;
    }

    private static int getComponent(IntVector3D vec, int dir) {
        if (dir == 0) return vec.getX();
        if (dir == 1) return vec.getY();
        if (dir == 2) return vec.getZ();
        throw new IllegalArgumentException("Invalid direction: " + dir);
    }

    private static IntVector3D setComponent(IntVector3D vec, int dir, int val) {
        if (dir == 0) return vec.setX(val);
        if (dir == 1) return vec.setY(val);
        if (dir == 2) return vec.setZ(val);
        throw new IllegalArgumentException("Invalid direction: " + dir);
    }

    private static IntVector3D addComponent(IntVector3D vec, int dir, int val) {
        return setComponent(vec, dir, getComponent(vec, dir) + val);
    }

    private static IntVector3D addComponentO(IntVector3D vec, int dir, IntVector3D o) {
        return setComponent(vec, dir, getComponent(vec, dir) + getComponent(o, dir));
    }
}
