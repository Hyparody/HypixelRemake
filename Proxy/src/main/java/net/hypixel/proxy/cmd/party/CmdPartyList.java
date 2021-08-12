package net.hypixel.proxy.cmd.party;

import net.hypixel.network.base.player.BasePlayerInfo;
import net.hypixel.proxy.HyProxy;
import net.ultragrav.command.platform.BungeeCommand;

import java.util.Collections;

public class CmdPartyList extends BungeeCommand {
    public CmdPartyList() {
        addAlias("list");
    }

    @Override
    protected void perform() {
        HyProxy.getInstance().connection.controller.partyByPlayer(getSender().getUniqueId()).queue((r) -> {
            HyProxy.getInstance().connection.controller.playerLookupBulk(r.party.getPlayers(), Collections.singletonList("rank"))
                    .queue((r1) -> {
                        for (BasePlayerInfo basePlayerInfo : r1.playerInfoList) {
                            tell(String.format(" - %s %s", basePlayerInfo.data.get("rank"), basePlayerInfo.name)); //TODO rank
                        }
                    });
        });
    }
}
