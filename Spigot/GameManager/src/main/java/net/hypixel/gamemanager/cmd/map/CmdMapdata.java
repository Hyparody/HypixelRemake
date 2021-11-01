package net.hypixel.gamemanager.cmd.map;

import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.creator.MapParser;
import net.ultragrav.command.platform.SpigotCommand;

import java.util.function.Function;

public class CmdMapdata extends SpigotCommand {
    public CmdMapdata() {
        addAlias("mapdata");

        setAllowConsole(false);

        addChildren(
                new CmdMapCreator(),
                new CmdMapFinish()
        );
    }
}
