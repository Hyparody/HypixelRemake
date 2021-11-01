package net.hypixel.network.master.servermanager.cmd;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.event.MasterEventHandler;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.key.KeyManager;
import net.hypixel.network.master.key.MasterKey;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.UltraCommand;
import net.ultragrav.command.provider.impl.StringProvider;
import net.ultragrav.command.wrapper.chat.TextUtil;

import javax.swing.plaf.TextUI;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class CmdServerCreate extends UltraCommand {
    public CmdServerCreate() {
        addAlias("create");
        addParameter(Parameter.builder(StringProvider.getInstance()).name("server type").build());
        addParameter(Parameter.builder(StringProvider.getInstance()).name("game type").defaultValue(null).build());
        addParameter(Parameter.builder(StringProvider.getInstance()).name("game mode").defaultValue(null).build());
        MasterEvents.getInstance().subscribe(this);
    }

    @Override
    protected void perform() {
        // Generate Key
        MasterKey masterKey = MasterControl.getInstance().keyManager.generate(token(10), 1);
        GameType gameType = GameTypes.REGISTRY.get(getArgument(1));
        GameMode gameMode = gameType != null ? gameType.modeRegistry.get(getArgument(2)) : null;

        ServerCreationSettings settings = ServerCreationSettings.builder(masterKey.key)
                .serverType(ServerType.valueOf(getArgument(0)))
                .gameType(GameTypes.REGISTRY.get(getArgument(1)))
                .gameMode(gameMode)
                .build();

        tell("Server Queued.");

        MasterControl.getInstance().serverManager.createServer(settings)
                .thenAccept(info -> tell("Server Created: " + info.name + " at " + info.ip + ":" + info.port));

        tell("The server may take a few seconds to start up.");
    }

    private static final char[] tokenChars = "1234567890abcdefghijklmnopqrstuvwxyz".toCharArray();
    public static String token(int length) {
        Random rand = ThreadLocalRandom.current();
        StringBuilder ret = new StringBuilder();
        for (int i = 0; i < length; i++) ret.append(tokenChars[rand.nextInt(tokenChars.length)]);
        return ret.toString();
    }
}
