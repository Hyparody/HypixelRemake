package net.hypixel.mapedit.cmd;

import net.hypixel.gamemanager.cmd.map.CmdMapCreator;
import net.hypixel.mapedit.MapEdit;
import net.ultragrav.command.platform.SpigotCommand;

public class CmdMapdata extends SpigotCommand {
    public CmdMapdata(MapEdit parent) {
        addAlias("mapdata");

        setAllowConsole(false);

        addChildren(
                new CmdMapSetname(parent),
                new CmdMapFinish(parent)
        );
    }
}
