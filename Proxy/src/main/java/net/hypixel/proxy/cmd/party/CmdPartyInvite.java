package net.hypixel.proxy.cmd.party;

import net.hypixel.network.packet.party.response.ResponsePartyInvite;
import net.hypixel.proxy.HyProxy;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.platform.BungeeCommand;
import net.ultragrav.command.provider.impl.StringProvider;

import java.util.Collections;

public class CmdPartyInvite extends BungeeCommand {
    public CmdPartyInvite() {
        addAlias("invite");
        addParameter(Parameter.builder(StringProvider.getInstance()).name("player").desc("The player to invite.").build());
    }

    @Override
    protected void perform() {
        String playerName = getArgument(0);
        // TODO: Differentiate between non-existant players and offline players
        HyProxy.getInstance().connection.controller.playerLookup(playerName, Collections.singletonList("rank")).queue((r) -> {
            if (r.playerInfo == null) {
                tell("&9&m-----------------------------");
//                tell("&cCouldn't find a player with that name!"); Doesn't exist
                tell("&cYou cannot invite that player since they're not online.");
                tell("&9&m-----------------------------");
                return;
            }

            HyProxy.getInstance().connection.controller.partyInviteOrCreate(getSender().getUniqueId(), r.playerInfo.id)
                    .queue((r1) -> {
                        if (r1.result == ResponsePartyInvite.PartyInviteResult.SUCCESS) {
                            //Success
                            if (r1.created) {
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
