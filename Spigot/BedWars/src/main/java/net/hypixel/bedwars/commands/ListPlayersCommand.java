package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.PermissionLevel;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.Meta;

import java.io.*;

public class ListPlayersCommand extends HypixelCommand<Bedwars> {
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
