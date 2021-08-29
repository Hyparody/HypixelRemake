package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.network.base.game.GameState;
import net.hypixel.util.commands.InstanceCommand;
import net.hypixel.network.base.player.PermissionLevel;

public class ForceStartCommand extends InstanceCommand<Bedwars> {
    public ForceStartCommand(Bedwars parent) {
        super(parent);
        addAlias("forcestart");
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        if (getGame().getGameState() != GameState.QUEUE) {
            tell("§cThe game has already started!");
            return;
        }
//        if (Bukkit.getServer().getOnlinePlayers().size() < 2) {
//            sender.sendMessage("§cYou need at least 2 players to start a game!");
//            return;
//        }
        tell("§aThe game has started!");
        getGame().startGame();
    }
}
