package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.GameState;
import net.hypixel.bedwars.edit.EditItems;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class EditCommand implements CommandExecutor {
    Bedwars parent;

    public EditCommand(Bedwars parent) {
        this.parent = parent;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cYou must be a player to execute that command!");
            return true;
        }
        if (!sender.hasPermission("hypixel.admin")) {
            sender.sendMessage("§cYou must be at least admin rank to execute that command!");
            return true;
        }
        if (parent.getState() != GameState.QUEUE) {
            sender.sendMessage("§cThe game has already started!");
            return true;
        }
        for (BedwarsPlayer player : parent.getPlayerManager().getPlayers()) {
            if (!player.getPlayer().hasPermission("hypixel.admin")) {
                player.getPlayer().kickPlayer("§cThis server is going under maintenance! Please rejoin");
            }
        }
        parent.getPlayerManager().getPlayer(((Player) sender).getUniqueId()).enableEditMode();
        return true;
    }
}
