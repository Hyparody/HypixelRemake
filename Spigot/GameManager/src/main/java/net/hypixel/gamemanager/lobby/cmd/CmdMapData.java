package net.hypixel.gamemanager.lobby.cmd;

import net.ultragrav.command.platform.SpigotCommand;

public class CmdMapData extends SpigotCommand {
    public CmdMapData() {
        addAlias("mapdata");
        addChildren(new CmdMapCreator());
    }
}
