package net.hypixel.mapedit.cmd;

import net.hypixel.gamemanager.cmd.map.CmdMapCreator;
import net.hypixel.gamemanager.map.creator.MapCreator;
import net.hypixel.gamemanager.map.creator.MapDataCreator;
import net.hypixel.mapedit.MapEdit;
import net.hypixel.util.SchemUtil;
import net.ultragrav.asyncworld.AsyncWorld;
import net.ultragrav.asyncworld.SpigotAsyncWorld;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.command.platform.SpigotCommand;
import net.ultragrav.command.provider.impl.StringProvider;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.compressors.StandardCompressor;
import net.ultragrav.utils.CuboidRegion;
import net.ultragrav.utils.IntVector3D;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class CmdMapFinish extends SpigotCommand {
    private MapEdit parent;

    public CmdMapFinish(MapEdit parent) {
        this.parent = parent;

        addAlias("finish");
    }

    @Override
    protected void perform() {
        new Thread(() -> {
            tell("&aCreating schematic...");
            World world = parent.mapManager.getWorld().getBukkitWorld();
            Location pos1 = new Location(world, -250, 0, -250);
            Location pos2 = new Location(world, 250, 255, 250);

            CuboidRegion reg = new CuboidRegion(pos1, pos2);
            AsyncWorld aw = new SpigotAsyncWorld(pos1.getWorld());
            Schematic schem = new Schematic(IntVector3D.ZERO, aw, reg);
            tell("&aShrinking schematic...");
            schem = SchemUtil.airShrink(schem);
            tell("&aCopied map! Parsing...");

            GravSerializer serializer = new GravSerializer();
            new MapCreator(schem).toMapFile(parent.mapDisplayName)
                    .serialize(serializer);

            //Tell the user it's done parsing.
            tell("&aParsed map! Pushing to MasterControl ...");
            parent.connectionManager.controller.saveMap(parent.mapName, StandardCompressor.instance.compress(serializer.toByteArray()))
                    .queue().thenAccept(res -> tell("&aSaved map! Done!"));
        }).start();

    }
}
