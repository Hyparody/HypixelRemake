package net.hypixel.proxy;

import lombok.Getter;
import net.hypixel.config.server.ProxyConfig;
import net.hypixel.network.packet.basic.request.RequestServerShutdown;
import net.hypixel.network.packet.proxy.request.RequestAfkPlayer;
import net.hypixel.network.packet.proxy.request.RequestMovePlayerServer;
import net.hypixel.network.packet.proxy.request.RequestSendPlayerMessage;
import net.hypixel.network.packet.proxy.response.ResponseMovePlayer;
import net.hypixel.network.subscriptions.RequestSubscription;
import net.hypixel.network.subscriptions.RequestSubscriptions;
import net.hypixel.proxy.cmd.*;
import net.hypixel.proxy.cmd.party.CmdParty;
import net.hypixel.proxy.events.DisconnectEvent;
import net.hypixel.proxy.events.JoinEvent;
import net.hypixel.proxy.events.PermissionEvents;
import net.hypixel.proxy.events.PingEvent;
import net.hypixel.proxy.party.ProxyPartyManager;
import net.hypixel.proxy.player.ProxyPlayer;
import net.hypixel.proxy.player.ProxyPlayerManager;
import net.hypixel.proxy.server.ServerManager;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Plugin;
import net.ultragrav.chat.serialization.ComponentSerialization;

import java.io.File;
import java.net.ProxySelector;
import java.util.concurrent.TimeUnit;

@Getter
public class HyProxy extends Plugin {
    private ProxyConfig config;

    private ProxyPlayerManager playerManager;
    private ProxyPartyManager partyManager;
    private ServerManager serverManager;

    public MasterConnectionManager connection;

    private static HyProxy instance;
    public static HyProxy getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        RequestSubscriptions.getInstance().subscribe(this);

        this.config = ProxyConfig.fromFile(new File("proxy.json"));

        // Initialize the connection
        this.connection = new MasterConnectionManager();

        try {
            this.connection.init(config);
            this.connection.connect();
        } catch(Exception e) {
            e.printStackTrace();
            System.out.println("Could not establish MasterControl connection, this proxy will not work as expected!");
            return; // Avoid attempting to load players from the failed connection
        }

        this.playerManager = new ProxyPlayerManager(this.connection);
        this.partyManager = new ProxyPartyManager();
        this.serverManager = new ServerManager(this);

        getProxy().getPluginManager().registerListener(this, new JoinEvent(this));
        getProxy().getPluginManager().registerListener(this, new PingEvent(this));
        getProxy().getPluginManager().registerListener(this, new DisconnectEvent(this));
        getProxy().getPluginManager().registerListener(this, new PermissionEvents(this));
        this.connection.autoPoll();
        getProxy().getScheduler().schedule(this, this.playerManager::update, 250, 250, TimeUnit.MILLISECONDS);

        registerCommands();
    }

    private void registerCommands() {
        new CmdLobby(this).register();
        new CmdPlay(this).register();
        new CmdServer(this).register();
        new CmdMaster(this).register();
        new CmdMapedit(this).register();

        new CmdFind(this).register();
        new CmdParty(this).register();
    }

    @RequestSubscription
    public void onSend(RequestMovePlayerServer request) {
        ProxyPlayer player = playerManager.getPlayer(request.player);
        if (!request.silent) {
            player.sendMessage("&aSending you to " + request.server.name + "!");
        }
        player.sendToServer(request.server)
                .thenAccept(success -> connection.client.respond(request.reqId, new ResponseMovePlayer(success)));
    }

    @RequestSubscription
    public void onAfk(RequestAfkPlayer request) {
        ProxyPlayer player = playerManager.getPlayer(request.player);
        player.afk();
    }

    @RequestSubscription
    public void onMessage(RequestSendPlayerMessage request) {
        ProxyPlayer pl = playerManager.getPlayer(request.player);
        pl.sendMessage(request.message);
    }

    @RequestSubscription
    public void onShutdown(RequestServerShutdown request) {
        if (request.force) {
            getLogger().info("Shutting down...");
            ProxyServer.getInstance().stop();
        } else {
            getLogger().info("Shutting down in 10 seconds...");
            ProxyServer.getInstance().getScheduler().schedule(this, () -> {
                ProxyServer.getInstance().stop();
            }, 10, TimeUnit.SECONDS);
        }
    }
}
