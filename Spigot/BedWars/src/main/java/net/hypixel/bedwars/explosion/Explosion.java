package net.hypixel.bedwars.explosion;

import com.google.common.util.concurrent.AtomicDouble;
import lombok.Builder;
import net.hypixel.util.LineUtil;
import net.minecraft.server.v1_12_R1.*;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

@Builder
public class Explosion {
    private static final int RAYS_CAST = 6;

    private final org.bukkit.entity.Entity source;
    private final Location location;
    private final float size;
    private final boolean doKb;
    private final Function<Block, Boolean> allowBreak;
    private final boolean doParticle = true;

    public void run() {
        IntVector3D origin = IntVector3D.fromBukkitVector(location.toVector());

        int mult = (int) Math.ceil(size / RAYS_CAST);

        List<Location> toBreak = new ArrayList<>(3000);

        boolean visualize = false;

        for (int i = -RAYS_CAST; i <= RAYS_CAST; i++) {
            for (int j = -RAYS_CAST; j <= RAYS_CAST; j++) {
                for (int k = -RAYS_CAST; k <= RAYS_CAST; k++) {
                    if (!(i == -RAYS_CAST || i == RAYS_CAST || j == -RAYS_CAST || j == RAYS_CAST || k == -RAYS_CAST || k == RAYS_CAST))
                        continue;

                    IntVector3D end = origin.add(new IntVector3D(i, j, k).multiply(mult));

                    AtomicDouble pow = new AtomicDouble(this.size * (0.7 + ThreadLocalRandom.current().nextFloat() * 0.6));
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

        Map<EntityHuman, Vec3D> toKb = new HashMap<>();

        // Handle KB before removing blocks
        if (doKb) {
            Entity nmsSource = ((CraftEntity) source).getHandle();

            World nmsWorld = ((CraftWorld) location.getWorld()).getHandle();

            Vec3D vec = new Vec3D(location.getX(), location.getY(), location.getZ());
            float kbRad = this.size * 2.0f;
            Collection<org.bukkit.entity.Entity> entities = location.getWorld().getNearbyEntities(location, kbRad + 1, kbRad + 1, kbRad + 1);

            for (org.bukkit.entity.Entity ent : entities) {
                if ((ent instanceof ArmorStand) && !((ArmorStand) ent).isVisible()) continue; // Don't hit invisible armor stands

                double dist = ent.getLocation().distance(location);

                double fracRad = dist / kbRad;
                if (fracRad > 1.) continue;

                double dx = ent.getLocation().getX() - location.getX();
                double dy = ent.getLocation().getY() + ent.getHeight() - location.getY();
                double dz = ent.getLocation().getZ() - location.getZ();
                double dlen = Math.sqrt(dx*dx + dy*dy + dz*dz);

                if (dlen == 0) continue; // We don't know where to knock the player (Minecraft does this too)

                double dxNorm = dx / dlen;
                double dyNorm = dy / dlen;
                double dzNorm = dz / dlen;

                Entity nmsEnt = ((CraftEntity) ent).getHandle();

                double blockReduction = nmsWorld.a(vec, nmsEnt.getBoundingBox());
                double specialReduction = (1 - fracRad) * blockReduction;

                boolean wasDamaged = nmsEnt.damageEntity(new EntityDamageSource("explosion.player", nmsSource),
                        (float) ((int) ((specialReduction * specialReduction + specialReduction) / 2.0D * 8.0D * kbRad + 1.0D)));

                if (!wasDamaged && !(nmsEnt instanceof EntityTNTPrimed || nmsEnt instanceof EntityFallingBlock)) continue;

                nmsEnt.motX += dx * specialReduction;
                nmsEnt.motY += dy * specialReduction;
                nmsEnt.motZ += dz * specialReduction;

                if (nmsEnt instanceof EntityHuman) {
                    EntityHuman entityhuman = (EntityHuman) nmsEnt;

                    if (!entityhuman.isSpectator() && !entityhuman.abilities.isFlying) { // Paper - Disable explosion knockback
                        toKb.put(entityhuman, new Vec3D(dx * specialReduction, dy * specialReduction, dz * specialReduction));
                    }
                }
            }

            double d0 = location.getX();
            double d1 = location.getY();
            double d2 = location.getZ();

            List<BlockPosition> convertedToBreak = toBreak.stream()
                    .map(loc -> new BlockPosition(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()))
                    .collect(Collectors.toList());

            for (EntityHuman player : nmsWorld.players) {
                if (player.d(d0, d1, d2) < 4096d) {
                    ((EntityPlayer) player).playerConnection.sendPacket(new PacketPlayOutExplosion(d0, d1, d2, size, convertedToBreak, toKb.get(player)));
                }
            }
        }

        if (doParticle) {
            location.getWorld().spawnParticle(this.size >= 2f ? Particle.EXPLOSION_HUGE : Particle.EXPLOSION_LARGE, location, 1, 1, 0, 0);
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
