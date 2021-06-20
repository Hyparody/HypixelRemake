package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import net.hypixel.util.items.NBTUtils;
import net.ultragrav.command.UltraCommand;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class SendNBTCommand extends HypixelCommand<Bedwars> {
    public SendNBTCommand(Bedwars parent) {
        super(parent);

        addAlias("sendnbt");
        setAllowConsole(false);
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        Player sender = (Player)getPlayer().getWrappedObject();
        ItemStack item = sender.getInventory().getItemInMainHand();
        sender.sendMessage(NBTUtils.getString(item, "editItem"));
    }
}
