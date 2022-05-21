package net.hypixel.proxy.cmd.party;

import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.cmd.HypixelCommand;

public class CmdParty extends HypixelCommand {
    public CmdParty(HyProxy parent) {
        super(parent);

        this.addAliases("party", "p");

        setPermissionLevel(PermissionLevel.DEFAULT);

        addChildren(
                new CmdPartyInvite(parent)
        );
    }

    @Override
    protected void perform() {
        // TODO:
    }
}
