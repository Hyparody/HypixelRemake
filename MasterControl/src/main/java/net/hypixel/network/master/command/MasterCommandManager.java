package net.hypixel.network.master.command;

import net.ultragrav.command.UltraCommand;
import net.ultragrav.command.registry.CustomRegistry;

import java.util.Arrays;

public class MasterCommandManager {
    private static MasterCommandManager instance;

    public static MasterCommandManager getInstance() {
        return instance;
    }

    public MasterCommandManager() {
        instance = this;
        new CustomRegistry();
    }

    public void register(UltraCommand command) {
        CustomRegistry.getInstance().register(command);
    }

    public boolean processCommand(MasterCommandSender player, String command) {
        // Split into the command, and the arguments to it.
        String[] split = command.split(" ");
        if (split.length == 0) return false;
        String commandName = split[0];
        String[] args = new String[split.length - 1];
        System.arraycopy(split, 1, args, 0, args.length);

        CustomRegistry.getInstance().execute(player, commandName, Arrays.asList(args));
        return true;
    }
}
