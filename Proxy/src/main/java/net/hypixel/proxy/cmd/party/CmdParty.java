package net.hypixel.proxy.cmd.party;

import net.ultragrav.command.platform.BungeeCommand;

public class CmdParty extends BungeeCommand {
    public CmdParty() {
        this.addAliases("party", "p");

        addChildren();
    }
}
