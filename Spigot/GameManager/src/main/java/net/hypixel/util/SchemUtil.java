package net.hypixel.util;

import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.nbt.wrapper.TagCompound;
import net.ultragrav.utils.IntVector3D;

import java.util.HashMap;
import java.util.Map;

public class SchemUtil {
    public static Schematic airShrink(Schematic schem) {
        int[][][] blocks = schem.getBlocks();
        byte[][][] emittedLight = schem.getEmittedLight();

        int xBottom = 0;
        int yBottom = 0;
        int zBottom = 0;

        // Try to shrink x below
        Label_1:
        while (true) {
            for (int y = 0; y < blocks.length; y++) {
                for (int z = 0; z < blocks[0][0].length; z++) {
                    if (blocks[y][0][z] != 0)
                        break Label_1;
                }
            }
            blocks = cutLayerX(blocks, 0);
            emittedLight = cutLayerX(emittedLight, 0);
            xBottom++;
        }

        // Try to shrink x above
        Label_1:
        while (true) {
            int xPos = blocks[0].length - 1;
            for (int y = 0; y < blocks.length; y++) {
                for (int z = 0; z < blocks[0][0].length; z++) {
                    if (blocks[y][xPos][z] != 0)
                        break Label_1;
                }
            }
            blocks = cutLayerX(blocks, xPos);
            emittedLight = cutLayerX(emittedLight, xPos);
        }

        // Try to shrink z below
        Label_1:
        while (true) {
            for (int y = 0; y < blocks.length; y++) {
                for (int x = 0; x < blocks[0].length; x++) {
                    if (blocks[y][x][0] != 0)
                        break Label_1;
                }
            }
            blocks = cutLayerZ(blocks, 0);
            emittedLight = cutLayerZ(emittedLight, 0);
            zBottom++;
        }

        // Try to shrink z above
        Label_1:
        while (true) {
            int zPos = blocks[0][0].length - 1;
            for (int y = 0; y < blocks.length; y++) {
                for (int x = 0; x < blocks[0].length; x++) {
                    if (blocks[y][x][zPos] != 0)
                        break Label_1;
                }
            }
            blocks = cutLayerZ(blocks, zPos);
            emittedLight = cutLayerZ(emittedLight, zPos);
        }

        // Try to shrink Y below
        Label_1:
        while (true) {
            for (int x = 0; x < blocks[0].length; x++) {
                for (int z = 0; z < blocks[0][0].length; z++) {
                    if (blocks[0][x][z] != 0)
                        break Label_1;
                }
            }
            blocks = cutLayerY(blocks, 0);
            emittedLight = cutLayerY(emittedLight, 0);
            yBottom++;
        }

        // Try to shrink Y above
        Label_1:
        while (true) {
            int yPos = blocks.length - 1;
            for (int x = 0; x < blocks[0].length; x++) {
                for (int z = 0; z < blocks[0][0].length; z++) {
                    if (blocks[yPos][x][z] != 0)
                        break Label_1;
                }
            }
            blocks = cutLayerY(blocks, yPos);
            emittedLight = cutLayerY(emittedLight, yPos);
        }

        IntVector3D origin = schem.getOrigin().subtract(xBottom, yBottom, zBottom);
        IntVector3D dimensions = new IntVector3D(blocks[0].length, blocks.length, blocks[0][0].length);
        Map<IntVector3D, TagCompound > tiles = new HashMap<>();
        for (Map.Entry<IntVector3D, TagCompound> ent : schem.getTiles().entrySet()) {
            tiles.put(ent.getKey().subtract(xBottom, yBottom, zBottom), ent.getValue());
        }

        return new Schematic(origin, dimensions, blocks, emittedLight, tiles);
    }

    private static int[][][] cutLayerY(int[][][] input, int pos) {
        int[][][] ret = new int[input.length - 1][input[0].length][input[0][0].length];

        System.arraycopy(input, 0, ret, 0, pos);
        System.arraycopy(input, pos + 1, ret, pos, ret.length - pos);

        return ret;
    }

    private static int[][][] cutLayerX(int[][][] input, int pos) {
        int[][][] ret = new int[input.length][input[0].length - 1][input[0][0].length];

        for (int i = 0; i < ret.length; i++) {
            System.arraycopy(input[i], 0, ret[i], 0, pos);
            System.arraycopy(input[i], pos + 1, ret[i], pos, ret[0].length - pos);
        }

        return ret;
    }

    private static int[][][] cutLayerZ(int[][][] input, int pos) {
        int[][][] ret = new int[input.length][input[0].length][input[0][0].length - 1];

        for (int i = 0; i < ret.length; i++) {
            for (int j = 0; j < ret[0].length; j++) {
                System.arraycopy(input[i][j], 0, ret[i][j], 0, pos);
                System.arraycopy(input[i][j], pos + 1, ret[i][j], pos, ret[0][0].length - pos);
            }
        }

        return ret;
    }

    private static byte[][][] cutLayerY(byte[][][] input, int pos) {
        byte[][][] ret = new byte[input.length - 1][input[0].length][input[0][0].length];

        System.arraycopy(input, 0, ret, 0, pos);
        System.arraycopy(input, pos + 1, ret, pos, ret.length - pos);

        return ret;
    }

    private static byte[][][] cutLayerX(byte[][][] input, int pos) {
        byte[][][] ret = new byte[input.length][input[0].length - 1][input[0][0].length];

        for (int i = 0; i < ret.length; i++) {
            System.arraycopy(input[i], 0, ret[i], 0, pos);
            System.arraycopy(input[i], pos + 1, ret[i], pos, ret[0].length - pos);
        }

        return ret;
    }

    private static byte[][][] cutLayerZ(byte[][][] input, int pos) {
        byte[][][] ret = new byte[input.length][input[0].length][input[0][0].length - 1];

        for (int i = 0; i < ret.length; i++) {
            for (int j = 0; j < ret[0].length; j++) {
                System.arraycopy(input[i][j], 0, ret[i][j], 0, pos);
                System.arraycopy(input[i][j], pos + 1, ret[i][j], pos, ret[0][0].length - pos);
            }
        }

        return ret;
    }
}
