package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.gamemanager.game.GameState;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import org.bukkit.entity.Player;

public class ForceStartCommand extends HypixelCommand<Bedwars> {
    public ForceStartCommand(Bedwars parent) {
        super(parent);
        addAlias("forcestart");
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        Player sender = (Player) getPlayer().getWrappedObject();
        if (getGame().getGameState() != GameState.QUEUE) {
            sender.sendMessage("§cThe game has already started!");
            return;
        }
//        if (Bukkit.getServer().getOnlinePlayers().size() < 2) {
//            sender.sendMessage("§cYou need at least 2 players to start a game!");
//            return;
//        }
        sender.sendMessage("§aThe game has started!");
        getGame().startGame();
    }
}
