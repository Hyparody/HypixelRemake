package net.hypixel.bedwars.explosion;

import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.Vector3D;
import org.bukkit.Location;

public class Explosion {
    public static void create(Location location, double power) {

        Vector3D position = Vector3D.fromBukkitVector(location.toVector());
        AsyncWorld world = new SpigotAsyncWorld(location.getWorld());
        world.syncFastRefreshChunksInRegion(new CuboidRegion(null, position.subtract(7, 7,7), position.add(7, 7, 7)),
                100);

        for (int i = -6; i <= 6; i++) {
            for (int j = -6; j <= 6; j++) {
                for (int k = -6; k <= 6; k++) {
                    if(!(i == -6 || i == 6 || j == -6 || j == 6 || k == -6 || k == 6))
                        continue;

                    double rx = 0, ry = 0, rz = 0;
                    double dx, dy, dz;
                    double length = Math.sqrt(i * i + j * j + k * k);
                    dx = i / length;
                    dy = j / length;
                    dz = k / length;

                    double p = power;

                    while(p > 0) {



                        //Move 1 block in direction [dx, dy, dz]
                        rx += dx;
                        ry += dy;
                        rz += dz;
                    }
                }
            }
        }

    }
}
