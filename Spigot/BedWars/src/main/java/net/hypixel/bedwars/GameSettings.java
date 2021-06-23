package net.hypixel.bedwars;

import net.hypixel.util.BlockOverride;
import net.minecraft.server.v1_12_R1.Blocks;

public class GameSettings {
    public GameSettings() {
        explosionResistances();
    }

    BlockOverride glass = new BlockOverride(Blocks.GLASS);

    private void explosionResistances() {
        glass.set("durability", Float.MAX_VALUE);
    }

    private void disableExplosionResistances() {
        glass.revertAll();
    }

    public void disable() {
        disableExplosionResistances();
    }
}
