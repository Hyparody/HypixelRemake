package net.hypixel.proxy.cmd.party;

import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.cmd.HypixelCommand;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.platform.BungeeCommand;
import net.ultragrav.command.provider.impl.StringProvider;

import java.util.Collections;

public class CmdPartyInvite extends HypixelCommand {
    public CmdPartyInvite(HyProxy parent) {
        super(parent);

        addAlias("invite");

        setDescription("Invite another player to your party");

        addParameter(Parameter.builder(StringProvider.getInstance()).name("player").build());
    }

    @Override
    protected void perform() {
        String playerName = getArgument(0);
        // TODO: Differentiate between non-existant players and offline players
        HyProxy.getInstance().connection.controller.playerLookup(playerName, Collections.singletonList("rank")).thenAccept((r) -> {
            if (r.playerInfo == null) {
                tell("&9&m-----------------------------");
//                tell("&cCouldn't find a player with that name!"); Doesn't exist
                tell("&cYou cannot invite that player since they're not online.");
                tell("&9&m-----------------------------");
                return;
            }

            HyProxy.getInstance().connection.controller.partyInviteOrCreate(getSender().getUniqueId(), r.playerInfo.id)
                    .thenAccept((r1) -> {
                        switch (r1.result) {
                            case SUCCESS -> {
                                tell("Success!");
                            }
                            case ALREADY_INVITED -> {
                                tell("Player was already invited");
                            }
                            case INVALID_PARTY -> {
                                tell("Help, something borked");
                            }
                            case INVALID_PLAYER -> {
                                tell("This shouldn't happen");
                            }
                            case FAILURE -> {
                                tell("An unknown error occurred!");
                            }
                        }
                    });
        });
    }
}
