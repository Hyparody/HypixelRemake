package net.hypixel.bedwars.commands;

import net.hypixel.util.items.NBTUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class SendNBTCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] strings) {
        if(!sender.hasPermission("hypixel.admin")){
            sender.sendMessage("§cYou must be at least admin rank to execute that command!");
            return true;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage("§cYou must be a player to execute that command!");
            return true;
        }
        Player player = (Player) sender;

        ItemStack item = player.getInventory().getItemInMainHand();
        player.sendMessage(NBTUtils.getString(item, "editItem"));
        return true;
    }
}
