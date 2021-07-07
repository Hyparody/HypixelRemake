package net.hypixel.gamemanager.commands;

import net.hypixel.gamemanager.game.Game;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import net.ultragrav.command.Parameter;

public class CmdSetrank extends HypixelCommand<Game<?, ?>> {
    public CmdSetrank(Game<?, ?> game) {
        super(game);

        addAlias("setrank");

        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        // TODO: Commands for all games
    }
}
