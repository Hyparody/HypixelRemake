package net.hypixel.gamemanager.cmd;

import net.hypixel.gamemanager.game.Game;
import net.hypixel.util.commands.InstanceCommand;
import net.hypixel.network.base.player.PermissionLevel;

public class CmdSetrank extends InstanceCommand<Game<?, ?, ?>> {
    public CmdSetrank(Game<?, ?, ?> game) {
        super(game);

        addAlias("setrank");

        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        // TODO: Commands for all games
    }
}
