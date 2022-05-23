package net.hypixel.proxy.cmd.party;

import net.hypixel.constants.CommandConstants;
import net.hypixel.player.BasePlayerInfo;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.cmd.HypixelCommand;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.provider.impl.StringProvider;

import java.util.Collections;
import java.util.List;

public class CmdPartyInvite extends HypixelCommand {
    public CmdPartyInvite(HyProxy parent) {
        super(parent);

        addAlias("invite");

        setDescription("Invite another player to your party");

        addParameter(Parameter.builder(StringProvider.getInstance()).name("players...").varArg(true).build());
    }

    @Override
    protected void perform() {
        List<String> playerNames = getArgument(0);

        // TODO: Differentiate between non-existant players and offline players
        HyProxy.getInstance().connection.controller.playerLookupByNameBulk(playerNames, Collections.singletonList("rank")).thenAccept((r) -> {
            if (r.playerInfoList.isEmpty()) {
                tell("&9&m-----------------------------");
//                tell("&cCouldn't find a player with that name!"); Doesn't exist
                tell("&cCould not invite any players.");
                tell("&9&m-----------------------------");
                return;
            }

            for (BasePlayerInfo playerInfo : r.playerInfoList) {
                HyProxy.getInstance().connection.controller.partyInviteOrCreate(getSender().getUniqueId(), playerInfo.id)
                        .thenAccept((r1) -> {
                            switch (r1.result) {
                                case SUCCESS -> {
                                    // Do nothing. This is handled by the invite notice
                                }
                                case ALREADY_INVITED -> {
                                    tell(CommandConstants.SEPARATOR + "\n" +
                                            r1.player.displayName + "&c has already been invited to the party.\n" +
                                            CommandConstants.SEPARATOR
                                    );
                                }
                                case INVALID_PARTY -> {
                                    tell("&cA party could not be created.");
                                }
                                case INVALID_PLAYER -> {
                                    tell("&cThat player could not be invited.");
                                }
                                case FAILURE -> {
                                    tell(CommandConstants.UNKNOWN_ERROR);
                                }
                            }
                        });
            }
        });
    }
}
