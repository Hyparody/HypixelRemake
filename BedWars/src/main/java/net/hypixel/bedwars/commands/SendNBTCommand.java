package net.hypixel.bedwars.commands;

import net.hypixel.util.items.NBTUtils;
import net.ultragrav.command.UltraCommand;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class SendNBTCommand extends UltraCommand {

    public SendNBTCommand() {
        this.setAllowConsole(false);
    }

    @Override
    protected void perform() {
        Player sender = (Player)getPlayer().getWrappedObject();
        if(!sender.hasPermission("hypixel.admin")){
            sender.sendMessage("§cYou must be at least admin rank to execute that command!");
            return;
        }
        ItemStack item = sender.getInventory().getItemInMainHand();
        sender.sendMessage(NBTUtils.getString(item, "editItem"));
    }
}
