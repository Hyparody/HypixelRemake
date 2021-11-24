package net.hypixel.network.master.command;

import net.ultragrav.chat.components.TextComponent;
import net.ultragrav.command.UltraCommand;
import net.ultragrav.command.registry.CustomRegistry;
import net.ultragrav.command.registry.RegistryManager;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class MasterCommandManager {
    private static MasterCommandManager instance;

    public static MasterCommandManager getInstance() {
        return instance;
    }

    public MasterCommandManager() {
        instance = this;
    }

    public boolean processCommand(MasterCommandSender player, String command) {
        // Split into the command, and the arguments to it.
        String[] split = command.split(" ");
        if (split.length == 0) return false;
        String commandName = split[0];
        String[] args = new String[split.length - 1];
        System.arraycopy(split, 1, args, 0, args.length);

        if (!CustomRegistry.getInstance().execute(player, commandName, Arrays.asList(args))) {
            player.sendMessage(TextComponent.of("No such command."));
        }
        return true;
    }

    public List<String> tabComplete(MasterCommandSender player, String command) {
        // Split into the command, and the arguments to it.
        String[] split = command.split(" ");
        if (split.length == 0) return new ArrayList<>();
        String commandName = split[0];
        String[] args = new String[split.length - 1];
        System.arraycopy(split, 1, args, 0, args.length);

        return CustomRegistry.getInstance().tabComplete(player, commandName, Arrays.asList(args));
    }
}
