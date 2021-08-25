package net.hypixel.gamemanager.lobby.cmd;

import net.hypixel.gamemanager.map.creator.MapCreator;
import net.hypixel.gamemanager.map.creator.MapDataCreator;
import net.ultragrav.command.platform.SpigotCommand;

public class CmdMapCreator extends SpigotCommand {
    public static MapDataCreator creator;
    public CmdMapCreator() {
        addAlias("creator");
    }

    @Override
    protected void perform() {
        //If creator is null, make a new one, else, call finish it and tell the player it was cancelled.
        if (creator == null) {
            creator = new MapDataCreator();
            tell("&aCreation started.");
        } else {
            tell("&cCreation cancelled.");
            creator.finish();
            creator = null;
        }
    }
}
