package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class DebugCommand extends HypixelCommand<Bedwars> {
    public DebugCommand(Bedwars parent) {
        super(parent);

        addAlias("debug");
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        Player player = Bukkit.getPlayer("UltraDev");
        CraftPlayer craftPlayer = (CraftPlayer) player;
        craftPlayer.getHandle().setHeadRotation(90);
    }
}
