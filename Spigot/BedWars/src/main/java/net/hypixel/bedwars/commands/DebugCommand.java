package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.LineUtil;
import net.hypixel.util.RayMarchUtils;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.provider.impl.DoubleProvider;
import net.ultragrav.utils.IntVector3D;
import net.ultragrav.utils.Vector3D;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class DebugCommand extends HypixelCommand<Bedwars> {
    public DebugCommand(Bedwars parent) {
        super(parent);

        addAlias("debug");
        setPermissionLevel(PermissionLevel.ADMIN);
        setAllowConsole(false);

        addParameter(Parameter.builder(DoubleProvider.getInstance()).name("distance").build());
    }

    @Override
    protected void perform() {
        double distance = getArgument(0);

        Player player = getSpigotPlayer();
        Vector3D start = Vector3D.fromBukkitVector(player.getLocation().toVector()).subtract(0.5, 0.5, 0.5);
        Vector3D end = start.add(Vector3D.fromBukkitVector(player.getLocation().getDirection()).multiply(distance));

        long st = System.currentTimeMillis();
        LineUtil.lineSupercover(start.asIntVector(), end.asIntVector(), vec -> {
            // Do nothing
            return false;
        });
        long et = System.currentTimeMillis();
        Bukkit.broadcastMessage("Raycast length " + distance + " completed in " + (et - st) + "ms");

        LineUtil.lineSupercover(start.asIntVector(), end.asIntVector(), vec -> {
            vec.toBukkitVector().toLocation(player.getWorld()).getBlock().setType(Material.GOLD_BLOCK);
            return false;
        });
    }
}
