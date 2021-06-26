package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.RayMarchUtils;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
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
    }

    @Override
    protected void perform() {
        Player player = getSpigotPlayer();
        RayMarchUtils.preciseRayMarch(player.getLocation().toVector(), player.getLocation().getDirection(), 2d, vec -> {
            vec.toLocation(player.getWorld()).getBlock().setType(Material.GOLD_BLOCK);
            return false;
        });
    }
}
