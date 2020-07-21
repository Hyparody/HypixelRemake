package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class GetAllGroupArraysCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender.hasPermission("hypixel.admin")) {
            sender.sendMessage(ChatColor.GREEN + Bedwars.group1.toString());
            sender.sendMessage(ChatColor.GREEN + Bedwars.group2.toString());
            sender.sendMessage(ChatColor.GREEN + Bedwars.group3.toString());
            sender.sendMessage(ChatColor.GREEN + Bedwars.group4.toString());
            return true;
        } else {
            sender.sendMessage("§cYou must be at least admin rank to execute that command!");
        }
        return true;
    }
}
