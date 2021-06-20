package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.gamemanager.game.GameState;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class ForceStartCommand extends HypixelCommand<Bedwars> {
    public ForceStartCommand(Bedwars parent) {
        super(parent);
        addAlias("forcestart");
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        Player sender = (Player) getPlayer().getWrappedObject();
        if (!sender.hasPermission("hypixel.admin")) {
            sender.sendMessage("§cYou must be at least admin rank to execute that command!");
            return;
        }
        if (getGame().getGameState() != GameState.QUEUE) {
            sender.sendMessage("§cThe game has already started!");
            return;
        }
        if (Bukkit.getServer().getOnlinePlayers().size() < 2) {
            sender.sendMessage("§cYou need at least 2 players to start a game!");
            return;
        }

        List<BedwarsPlayer> toDistribute = new ArrayList<>(getGame().getPlayerManager().getPlayers());
        while (!toDistribute.isEmpty()) {
            for (BedwarsTeam team : getGame().getTeamManager().getTeams()) {
                if (toDistribute.size() == 0) {
                    break;
                }
                BedwarsPlayer player = toDistribute.remove(0);
                team.addPlayer(player);
            }
        }
        sender.sendMessage("§aThe game has started!");
        getGame().startGame();
    }
}
