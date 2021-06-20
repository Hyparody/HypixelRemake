package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import net.hypixel.util.items.NBTUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class DebugCommand extends HypixelCommand<Bedwars> {
    public DebugCommand(Bedwars parent) {
        super(parent);

        addAlias("debug");
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        getGame().getMapManager().placeLobby(true);
    }
}
