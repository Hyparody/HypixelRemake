package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.network.base.game.GameState;
import net.hypixel.util.commands.InstanceCommand;
import net.hypixel.network.base.player.PermissionLevel;

public class ForceEndCommand extends InstanceCommand<BedwarsPlayer, Bedwars> {
    public ForceEndCommand(Bedwars parent) {
        super(parent);
        addAlias("forceend");
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        if (getGame().getGameState() != GameState.GAME) {
            tell("§cThe game hasn't started yet!");
            return;
        }
        getGame().endGame();
    }
}
