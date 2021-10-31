package net.hypixel.proxy.events;

import net.hypixel.StaticConfig;
import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.ultragrav.chat.builder.ChatBuilder;
import net.ultragrav.chat.converters.BungeeTextConverter;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class JoinEvent implements Listener {
    private HyProxy parent;

    public JoinEvent(HyProxy parent) {
        this.parent = parent;
    }

    @EventHandler
    public void onLogin(LoginEvent ev) {
        UUID id = ev.getConnection().getUniqueId();
        String name = ev.getConnection().getName();

        CompletableFuture<ResponsePlayerData> playerDataFuture = parent.connection.controller.
                playerJoin(id, name).queue();

        JsonMeta data = playerDataFuture.join().data;
        parent.getPlayerManager().getLoadedData().put(id, data);
    }

    @EventHandler
    public void onLeave(PlayerDisconnectEvent ev) {
        parent.getPlayerManager().getLoadedData().remove(ev.getPlayer().getUniqueId());
        parent.getPlayerManager().removePlayer(parent.getPlayerManager().getPlayer(ev.getPlayer()));

        parent.connection.controller.playerQuit(ev.getPlayer().getUniqueId()).queue();
    }

    @EventHandler
    public void onJoin(ServerConnectEvent ev) {
        if (ev.getReason() == ServerConnectEvent.Reason.JOIN_PROXY) {
            ev.getPlayer().setTabHeader(
                    new ChatBuilder("&bYou are playing on &e&l" + StaticConfig.serverIp.toUpperCase()).convert(BungeeTextConverter.INSTANCE),
                    new ChatBuilder("&aRanks, Boosters & MORE! &c&l" + StaticConfig.serverStore.toUpperCase()).convert(BungeeTextConverter.INSTANCE)
            );

            JsonMeta data = parent.getPlayerManager().getLoadedData().get(ev.getPlayer().getUniqueId());
            if (data == null) {
                data = parent.connection.controller.playerData(ev.getPlayer().getUniqueId(), true).queue().join().data;
            }
            ProxyPlayer player = new ProxyPlayer(parent, ev.getPlayer(), data);
            parent.getPlayerManager().addPlayer(player);

            GameType type = player.getLastLobby();
            ServerInfo info = parent.connection.controller.assignLobby(type).queue().join().serverInfo;

            if (info == null) {
                ev.setCancelled(true);
                ev.getPlayer().connectToLimbo(null);
                return;
            }

            net.md_5.bungee.api.config.ServerInfo bungeeInfo = parent.getServerManager().getServer(info);

            ev.setTarget(bungeeInfo);
        }
    }
}
