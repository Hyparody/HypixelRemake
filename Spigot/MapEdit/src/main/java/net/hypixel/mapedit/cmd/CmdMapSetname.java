package net.hypixel.mapedit.cmd;

import net.hypixel.mapedit.MapEdit;
import net.ultragrav.command.platform.SpigotCommand;
import net.ultragrav.command.provider.impl.StringProvider;

import java.util.List;

public class CmdMapSetname extends SpigotCommand {
    private MapEdit parent;

    public CmdMapSetname(MapEdit parent) {
        this.parent = parent;

        addAlias("setname");

        parameterBuilder(StringProvider.getInstance()).name("name").varArg(true).build();
    }

    @Override
    protected void perform() {
        List<String> args = getArgument(0);
        String displayName = String.join(" ", args);

        parent.mapDisplayName = displayName;
    }
}
