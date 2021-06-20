package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.gamemanager.teams.Team;
import net.ultragrav.command.UltraCommand;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ListTeamsCommand extends UltraCommand {
    private Bedwars parent;

    public ListTeamsCommand(Bedwars parent) {
        this.parent = parent;
    }

    @Override
    protected void perform() {

        Player sender = (Player) getPlayer().getWrappedObject();

        if (!sender.hasPermission("hypixel.admin")) {
            sender.sendMessage("§cYou must be at least admin rank to execute that command!");
            return;
        }
        for (Team team : parent.getTeamManager().getTeams()) {
            sender.sendMessage("§a" + team.toString());
        }
    }
}
