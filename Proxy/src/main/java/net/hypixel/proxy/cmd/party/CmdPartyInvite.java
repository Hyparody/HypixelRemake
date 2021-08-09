package net.hypixel.proxy.cmd.party;

import com.google.common.collect.Lists;
import net.hypixel.network.base.connection.packet.party.response.ResponsePartyInvite;
import net.hypixel.proxy.Proxy;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.platform.BungeeCommand;
import net.ultragrav.command.provider.impl.StringProvider;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class CmdPartyInvite extends BungeeCommand {
    public CmdPartyInvite() {
        addAlias("invite");
        addParameter(Parameter.builder(StringProvider.getInstance()).name("player").desc("The player to invite.").build());
    }

    @Override
    protected void perform() {
        String playerName = getArgument(0);
        Proxy.getInstance().controller.playerLookup(playerName, Collections.singletonList("rank")).queue((r) -> {
            if (r.playerInfo == null) {
                tell(String.format("No player is online by the name %s.", playerName));
                return;
            }

            Proxy.getInstance().controller.partyInviteOrCreate(getSender().getUniqueId(), r.playerInfo.id)
                    .queue((r1) -> {
                        if (r1.result == ResponsePartyInvite.PartyInviteResult.SUCCESS) {
                            //Success
                            if(r1.created) {
                                //TODO
                            } else {
                                //TODO
                            }
                        } else {
                            //Failure
                            tell("Failed. " + r1.result.toString());
                        }
                    });
        });
    }
}
