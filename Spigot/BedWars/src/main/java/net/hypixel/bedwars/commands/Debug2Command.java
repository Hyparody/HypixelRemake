package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.commands.InstanceCommand;
import net.hypixel.network.base.player.PermissionLevel;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;

public class Debug2Command extends InstanceCommand<BedwarsPlayer, Bedwars> {
    public Debug2Command(Bedwars parent) {
        super(parent);

        addAlias("debug2");
        setPermissionLevel(PermissionLevel.ADMIN);
        setAllowConsole(false);
    }

    @Override
    protected void perform() {
        for (World world : Bukkit.getWorlds()) {
            Bukkit.broadcastMessage(world.getName() + " : " + world.getUID().toString());
        }

        Bukkit.broadcastMessage((getSpigotPlayer().getWorld() == getGame().getMapManager().getWorld().getBukkitWorld()) + " is the result");
        World w1 = getSpigotPlayer().getWorld();
        World w2 = getGame().getMapManager().getWorld().getBukkitWorld();
        Bukkit.broadcastMessage("Yours: " + getSpigotPlayer().getWorld().getUID().toString() + " OR " + getSpigotPlayer().getWorld().hashCode());
        Bukkit.broadcastMessage("Correct world: " + getGame().getMapManager().getWorld().getBukkitWorld().getUID().toString() + " OR " +
                getGame().getMapManager().getWorld().getBukkitWorld().hashCode());

        Bukkit.broadcastMessage("DIM NUMS: " + ((CraftWorld)w1).getHandle().dimension + " : " + ((CraftWorld)w2).getHandle().dimension);


        Location loc = getSpigotPlayer().getLocation();
        loc.setWorld(getGame().getMapManager().getWorld().getBukkitWorld());
        getSpigotPlayer().teleport(loc);

    }
}
