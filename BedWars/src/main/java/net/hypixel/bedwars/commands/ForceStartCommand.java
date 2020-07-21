package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.GameState;
import net.hypixel.gamemanager.teams.Team;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class ForceStartCommand implements CommandExecutor {
    Bedwars parent;

    public ForceStartCommand(Bedwars parent) {
        this.parent = parent;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("hypixel.admin")) {
            sender.sendMessage("§cYou must be at least admin rank to execute that command!");
            return true;
        }
        if (parent.getState() != GameState.QUEUE) {
            sender.sendMessage("§cThe game has already started!");
            return true;
        }
        if (Bukkit.getServer().getOnlinePlayers().size() < 2) {
            sender.sendMessage("§cYou need at least 2 players to start a game!");
            return true;
        }

        List<BedwarsPlayer> toDistribute = new ArrayList<>(parent.getPlayerManager().getPlayers());
        while (!toDistribute.isEmpty()) {
            for (Team team : parent.getTeamManager().getTeams()) {
                if (toDistribute.size() == 0) {
                    break;
                }
                BedwarsPlayer player = toDistribute.remove(0);
                team.addPlayer(player);
            }
        }
        sender.sendMessage("§aThe game has started!");
        parent.startGame();
        return true;
    }
}
