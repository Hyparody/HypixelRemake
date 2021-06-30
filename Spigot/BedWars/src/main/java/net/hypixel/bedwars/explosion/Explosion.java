package net.hypixel.bedwars.explosion;

import com.google.common.util.concurrent.AtomicDouble;
import com.sun.org.apache.xpath.internal.operations.Bool;
import net.hypixel.util.LineUtil;
import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.function.Function;

public class Explosion {
    private static final int RAYS_CAST = 6;

    public static void create(Location location, double power, Function<Block, Boolean> allowBreak) {
        IntVector3D origin = IntVector3D.fromBukkitVector(location.toVector());

        int mult = (int) Math.ceil(power / RAYS_CAST);

        List<Location> toBreak = new ArrayList<>();

        for (int i = -RAYS_CAST; i <= RAYS_CAST; i++) {
            for (int j = -RAYS_CAST; j <= RAYS_CAST; j++) {
                for (int k = -RAYS_CAST; k <= RAYS_CAST; k++) {
                    if (!(i == -RAYS_CAST || i == RAYS_CAST || j == -RAYS_CAST || j == RAYS_CAST || k == -RAYS_CAST || k == RAYS_CAST))
                        continue;

                    IntVector3D end = origin.add(new IntVector3D(i, j, k).multiply(mult)); // TODO

                    AtomicDouble pow = new AtomicDouble(power);
                    LineUtil.lineSupercover(origin, end, vec -> {
                        Block block = vec.toBukkitVector().toLocation(location.getWorld()).getBlock();
                        if (!allowBreak.apply(block)) return true;

                        Material type = block.getType();
                        double expRes = 1; // TODO: Get explosion resistance of block

                        double dec = pow.addAndGet(-expRes); // TODO: Randomness?
                        if (dec < 0) {
                            return true;
                        }


                        return false;
                    });
                }
            }
        }


    }
}
