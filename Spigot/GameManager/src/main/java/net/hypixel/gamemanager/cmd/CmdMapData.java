package net.hypixel.gamemanager.cmd;

import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.creator.MapParser;
import net.ultragrav.command.platform.SpigotCommand;

import java.util.function.Function;

public class CmdMapData<T extends MapData> extends SpigotCommand {
    public CmdMapData(Function<String, MapParser<T>> parserConstructor) {
        addAlias("mapdata");
        addChildren(
                new CmdMapCreator(),
                new CmdMapFinish<>(parserConstructor)
        );
    }
}
