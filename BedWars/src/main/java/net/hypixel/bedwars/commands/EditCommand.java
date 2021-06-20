package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.gamemanager.game.GameState;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import net.ultragrav.command.UltraCommand;
import org.bukkit.entity.Player;

public class EditCommand extends HypixelCommand<Bedwars> {
    public EditCommand(Bedwars parent) {
        super(parent);
        this.addAlias("edit");
        this.setAllowConsole(false);
        this.setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        Player player = (Player) getPlayer().getWrappedObject();

        if (getGame().getGameState() != GameState.QUEUE) {
            player.sendMessage("§cThe game has already started!");
            return;
        }
        for (BedwarsPlayer p : getGame().getPlayerManager().getPlayers()) {
            if (!p.getPermissionLevel().inherits(PermissionLevel.ADMIN)) {
                p.getPlayer().kickPlayer("§cThis server is going into maintenance! Please rejoin");
            }
        }
        player.sendMessage("§aEnabled edit mode!");
        getGame().getPlayerManager().getPlayer(player.getUniqueId()).enableEditMode();
    }
}
