package net.hypixel.util.collections;

import java.util.Arrays;
import java.util.function.IntFunction;

public class ArrayUtils {
    /**
     * Represent a 3D integer array as a string
     *
     * @param arr Integer array
     * @return String
     */
    public static String toString(int[][][] arr) {
        StringBuilder str = new StringBuilder("[");
        for (int[][] i : arr) {
            str.append(toString(i)).append(",");
        }
        str.append("]");
        return str.toString();
    }

    /**
     * Represent a 2D integer array as a string
     *
     * @param arr Integer array
     * @return String
     */
    public static String toString(int[][] arr) {
        StringBuilder str = new StringBuilder("[");
        for (int[] i : arr) {
            str.append(toString(i)).append(",");
        }
        str.append("]");
        return str.toString();
    }

    /**
     * Represent an integer array as a string
     *
     * @param arr Integer array
     * @return String
     */
    public static String toString(int[] arr) {
        StringBuilder str = new StringBuilder("[");
        for (int i : arr) {
            str.append(i).append(",");
        }
        str.append("]");
        return str.toString();
    }

    /**
     * Convert a 3D integer array into an object array
     *
     * @param in Integer array
     * @return Object array
     */
    public static Object[] arrayToObject(int[][][] in) {
        return Arrays.stream(in).toArray();
    }

    /**
     * Convert an arbitrary array into an object array
     *
     * @param in  Arbitrary array
     * @param <I> Type of in
     * @return Object array
     */
    public static <I> Object[] arrayToObject(I[] in) {
        return Arrays.stream(in).toArray();
    }

    /**
     * Cast an object array to an array of {@code T}
     *
     * @param in          Object arrau
     * @param clazz       Class of {@code T}
     * @param arrSupplier Array supplier
     * @param <T>         Type to cast to
     * @return Array of {@code T}
     */
    public static <T> T[] castArray(Object[] in, Class<T> clazz, IntFunction<T[]> arrSupplier) {
        return Arrays.stream(in)
                .map(clazz::cast)
                .toArray(arrSupplier);
    }

    /**
     * Cast an object array to a 3D integer array
     *
     * @param in Object array
     * @return Integer array
     */
    public static int[][][] castArrayToTripleInt(Object[] in) {
        return Arrays.stream(in)
                .map(obj -> castArrayToDoubleInt((Object[]) obj))
                .toArray(int[][][]::new);
    }

    /**
     * Cast an object array to a 2D integer array
     *
     * @param in Object array
     * @return Integer array
     */
    public static int[][] castArrayToDoubleInt(Object[] in) {
        return Arrays.stream(in)
                .map(int[].class::cast)
                .toArray(int[][]::new);
    }
}
