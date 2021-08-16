package net.hypixel.network.master.map;

import net.hypixel.network.base.game.GameMode;

public class MasterMap {
    private final byte[] map; //Compressed
    private final String name;
    private final GameMode mode;

    public MasterMap(byte[] map, String name, GameMode mode) {
        this.map = map;
        this.name = name;
        this.mode = mode;
    }
}
