package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.game.GameState;
import net.ultragrav.command.UltraCommand;
import org.bukkit.entity.Player;

public class EditCommand extends UltraCommand {
    Bedwars parent;

    public EditCommand(Bedwars parent) {
        this.parent = parent;
        this.addAlias("edit");
        this.setAllowConsole(false);
    }

    @Override
    protected void perform() {

        Player player = (Player) getPlayer().getWrappedObject();

        if (!getPlayer().hasPermission("hypixel.admin")) {
            player.sendMessage("§cYou must be at least admin rank to execute that command!");
            return;
        }
        if (parent.getGameState() != GameState.QUEUE) {
            player.sendMessage("§cThe game has already started!");
            return;
        }
        for (BedwarsPlayer p : parent.getPlayerManager().getPlayers()) {
            if (!p.getPlayer().hasPermission("hypixel.admin")) {
                p.getPlayer().kickPlayer("§cThis server is going under maintenance! Please rejoin");
            }
        }
        player.sendMessage("§aEnabled edit mode!");
        parent.getPlayerManager().getPlayer(((Player) sender).getUniqueId()).enableEditMode();
    }
}
