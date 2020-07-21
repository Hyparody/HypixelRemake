package net.hypixel.bedwars.commands;

import com.connorlinfoot.titleapi.TitleAPI;
import net.hypixel.bedwars.Bedwars;
import org.bukkit.Bukkit;
import org.bukkit.block.Bed;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Random;

public class OverrideInstallGameCommand implements CommandExecutor {
    Bedwars plugin;
    public OverrideInstallGameCommand(Bedwars instance){
        this.plugin = instance;
    }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(sender.hasPermission("hypixel.admin")){
            if(Bedwars.GameState.equalsIgnoreCase("queue")) {
                if (Bukkit.getServer().getOnlinePlayers().size() > 1) {
                    Random random = new Random();
                    for (Player player : Bukkit.getServer().getOnlinePlayers()) {
                        int team = random.nextInt(4);
                        if (team == 0) {
                            Bedwars.group1.add(player);
                        } else if (team == 1) {
                            Bedwars.group2.add(player);
                        } else if (team == 2) {
                            Bedwars.group3.add(player);
                        } else if (team == 3) {
                            Bedwars.group4.add(player);
                        } else {
                            player.sendMessage("§cError! Team index out of bounds. Please contact an admin.");
                        }
                        TitleAPI.sendTitle(player, 0, 20 * 3, 0, "§aThe game has started!", "");
                    }
                    sender.sendMessage("§aThe game has started!");
                    Bedwars.GameState = "game";
                    return true;
                } else {
                    sender.sendMessage("§cYou need at least 2 players to start a game!");
                }
            }else{
                sender.sendMessage("§cThe game has already started!");
            }
        }else{
            sender.sendMessage("§cYou must be at least admin rank to execute that command!");
        }
        return true;
    }
}
