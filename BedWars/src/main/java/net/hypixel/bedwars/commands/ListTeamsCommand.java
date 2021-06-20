package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import net.ultragrav.command.UltraCommand;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ListTeamsCommand extends HypixelCommand<Bedwars> {
    public ListTeamsCommand(Bedwars parent) {
        super(parent);

        addAlias("listteams");
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        Player sender = (Player) getPlayer().getWrappedObject();

        for (Team<?, ?> team : getGame().getTeamManager().getTeams()) {
            sender.sendMessage("§a" + team.toString());
        }
    }
}
