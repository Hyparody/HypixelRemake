package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.gamemanager.teams.Team;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class ListTeamsCommand implements CommandExecutor {
    private Bedwars parent;

    public ListTeamsCommand(Bedwars parent) {
        this.parent = parent;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender.hasPermission("hypixel.admin")) {
            for (Team team : parent.getTeamManager().getTeams()) {
                sender.sendMessage("§a" + team.toString());
            }
            return true;
        } else {
            sender.sendMessage("§cYou must be at least admin rank to execute that command!");
        }
        return true;
    }
}
