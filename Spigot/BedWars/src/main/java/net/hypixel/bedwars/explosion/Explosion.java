package net.hypixel.bedwars.explosion;

import com.google.common.util.concurrent.AtomicDouble;
import net.hypixel.util.LineUtil;
import net.minecraft.server.v1_12_R1.Entity;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class Explosion {
    private static final int RAYS_CAST = 6;

    /**
     * Creates an explosion at the given location with the given power.
     *
     * @param location   The location to create the explosion at.
     * @param power      The power of the explosion.
     * @param allowBreak A function that determines whether a block can be broken.
     */
    public static void create(Location location, double power, Function<Block, Boolean> allowBreak) {
        IntVector3D origin = IntVector3D.fromBukkitVector(location.toVector());

        int mult = (int) Math.ceil(power / RAYS_CAST);

        List<Location> toBreak = new ArrayList<>(3000);

        boolean visualize = false;

        for (int i = -RAYS_CAST; i <= RAYS_CAST; i++) {
            for (int j = -RAYS_CAST; j <= RAYS_CAST; j++) {
                for (int k = -RAYS_CAST; k <= RAYS_CAST; k++) {
                    if (!(i == -RAYS_CAST || i == RAYS_CAST || j == -RAYS_CAST || j == RAYS_CAST || k == -RAYS_CAST || k == RAYS_CAST))
                        continue;

                    IntVector3D end = origin.add(new IntVector3D(i, j, k).multiply(mult));

                    AtomicDouble pow = new AtomicDouble(power);
                    AtomicDouble lastDist = new AtomicDouble(0);
                    LineUtil.lineSupercover(origin, end, vec -> {
                        Block block = vec.toBukkitVector().toLocation(location.getWorld()).getBlock();
                        if (!allowBreak.apply(block)) return true;

                        double dist = origin.distance(vec);
                        double dDist = dist - lastDist.getAndSet(dist);

                        Material type = block.getType();

                        net.minecraft.server.v1_12_R1.Block b = net.minecraft.server.v1_12_R1.Block.getById(type.getId());
                        double expRes = 1 + b.a((Entity) null); // TODO: Get explosion resistance of block

                        if (type == Material.AIR) {
                            expRes = 0.6;
                        }

                        expRes += dDist * 0.65;

                        double dec = pow.addAndGet(-expRes); // TODO: Randomness?
                        if (dec < 0) {
                            return true;
                        }

                        if (type != Material.AIR && !visualize)
                            toBreak.add(vec.toBukkitVector().toLocation(location.getWorld()));
                        return false;
                    });
                }
            }
        }

        for (Location location1 : toBreak) {
            if (!visualize) {
                location1.getBlock().breakNaturally();
            } else {
                BlockState state = location1.getBlock().getState();
                state.setType(Material.STAINED_GLASS);
                state.setRawData((byte) 3);
                state.update(true);
            }
        }
    }
}
