package net.hypixel.bedwars.commands;

import net.hypixel.bedwars.Bedwars;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.util.commands.InstanceCommand;
import net.hypixel.network.base.player.PermissionLevel;
import net.ultragrav.asyncworld.schematics.Schematic;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;

public class DebugCommand extends InstanceCommand<BedwarsPlayer, Bedwars> {
    public DebugCommand(Bedwars parent) {
        super(parent);

        addAlias("debug");
        setPermissionLevel(PermissionLevel.ADMIN);
        setAllowConsole(false);
    }

    @Override
    protected void perform() {

        try {
            Schematic schem = new Schematic(new FileInputStream(getGame().getDefaultLobbySchematicFile()), null);
            File file = new File(getGame().getDataFolder(), UUID.randomUUID().toString());
            schem.save(new FileOutputStream(file), null);
            getGame().getMapManager().setLobbySchematic(schem);
        } catch (IOException e) {
            e.printStackTrace();
        }

        getGame().getMapManager().placeLobby(false);
    }
}
