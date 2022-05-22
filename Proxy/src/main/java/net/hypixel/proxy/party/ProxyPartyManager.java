package net.hypixel.proxy.party;

import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.PartyManager;
import net.hypixel.network.packet.party.request.RequestPartyInviteNotice;
import net.hypixel.network.packet.party.request.RequestPartyJoinNotice;
import net.hypixel.network.subscriptions.RequestSubscription;
import net.hypixel.network.subscriptions.RequestSubscriptions;
import net.hypixel.player.HypixelPlayerManager;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.ultragrav.chat.builder.ChatBuilder;
import net.ultragrav.command.wrapper.chat.ClickUtil;
import net.ultragrav.command.wrapper.chat.HoverUtil;

import java.util.UUID;

public class ProxyPartyManager extends PartyManager {
    public ProxyPartyManager() {
        RequestSubscriptions.getInstance().subscribe(this, ProxyPartyManager.class);
    }

    @Override
    protected ManagedParty getNewParty() {
        return new ManagedParty(this);
    }

    public void updatePlayerParty(UUID player, UUID partyId) {
        if (player == null)
            return;
        if (partyId == null) {
            setPlayerParty(player, null);
            return;
        }

        getLock().lock();
        ManagedParty party = byId(partyId);
        if (party == null) {
            party = getNewParty();
            party.setId(partyId);
        }
        setPlayerParty(player, party);
        getLock().unlock();
    }

    @RequestSubscription
    private void onJoin(RequestPartyInviteNotice notice) {
        ManagedParty party = byId(notice.partyId);
        //Check if we have this party
        if (party == null) {
            System.out.println("ERROR: Got RequestPartyInviteNotice for invalid party...");
            return;
        }

        //Notify party members
        for (UUID player : party.getPlayers()) {
            ProxyPlayer pl = HyProxy.getInstance().getPlayerManager().getPlayer(player);
            if (pl == null) continue; //Ignore players that are not on this proxy

            pl.sendMessage(new ChatBuilder()
                    .addText("&9&m------------------------------------------------\n")
                    .addText(notice.inviterDisplayName + "&e invited " + notice.playerDisplayName + "&e to the party! They have &c60&e seconds to accept.\n")
                    .addText("&9&m------------------------------------------------\n")
                    .build());
        }

        ProxyPlayer invited = HyProxy.getInstance().getPlayerManager().getPlayer(notice.player);
        if (invited == null) return;

        invited.sendMessage(new ChatBuilder()
                .addText("&9&m------------------------------------------------\n")
                .addText(notice.inviterDisplayName + "&e has invited you to join their party!\n" +
                        "&eYou have &c60&e seconds to accept. &6Click here to join!",
                        HoverUtil.text("&fClick to run\n&f/party accept " + notice.inviterName),
                        ClickUtil.command("/party accept " + notice.inviterName))
                .addText("&9&m------------------------------------------------\n")
                .build());
    }

    @RequestSubscription
    private void onJoin(RequestPartyJoinNotice notice) {
        if (notice.partyId == null)
            return;
        updatePlayerParty(notice.player.id, notice.partyId);
    }
}
