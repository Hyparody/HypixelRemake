package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.commands.InstanceCommand;
import net.hypixel.network.base.player.PermissionLevel;

public class ListPlayersCommand extends InstanceCommand<BedwarsPlayer, Bedwars> {
    public ListPlayersCommand(Bedwars parent) {
        super(parent);

        addAlias("listplayers");
        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        for (BedwarsPlayer pl : getGame().getPlayerManager().getPlayers()) {
            tell(pl.toString());
        }
    }
}
