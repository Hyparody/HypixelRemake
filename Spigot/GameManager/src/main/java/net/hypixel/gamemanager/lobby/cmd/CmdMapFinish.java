package net.hypixel.gamemanager.lobby.cmd;

import net.hypixel.gamemanager.lobby.LobbyMapData;
import net.hypixel.gamemanager.lobby.LobbyMapParser;
import net.hypixel.gamemanager.map.creator.MapCreator;
import net.hypixel.gamemanager.map.creator.MapDataCreator;
import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.command.platform.SpigotCommand;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class CmdMapFinish extends SpigotCommand {
    public CmdMapFinish() {
        addAlias("finish");
    }

    @Override
    protected void perform() {
        MapDataCreator cr = CmdMapCreator.creator;
        Location pos1 = cr.getPos1();
        Location pos2 = cr.getPos2();
        cr.finish();
        CmdMapCreator.creator = null;

        CuboidRegion reg = new CuboidRegion(pos1, pos2);
        AsyncWorld aw = new SpigotAsyncWorld(pos1.getWorld());
        Schematic schem = new Schematic(IntVector3D.ZERO, aw, reg);
        tell("&aCopied map! Parsing...");

        LobbyMapParser parser = new LobbyMapParser();
        LobbyMapData data = parser.handle(schem);

        //Tell the use it's done parsing.
        tell("&aParsed map! Saving to map.map ...");

        //Save the map.
        //Create new thread to save.
        new Thread(() -> {

            GravSerializer serializer = new GravSerializer();
            data.serialize(serializer);

            //Save to file "map.map".
            File file = new File("map.map");
            //Use writeToStream to save to file.
            try {
                serializer.writeToStream(new FileOutputStream(file));
            } catch (IOException e) {
                e.printStackTrace();
            }

            //Tell the user it's done.
            tell("&aSaved map! Done!");
        }).start();

    }
}
