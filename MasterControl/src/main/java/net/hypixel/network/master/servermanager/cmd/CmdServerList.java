package net.hypixel.network.master.servermanager.cmd;

import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.lobby.Lobby;
import net.hypixel.network.master.proxymanager.Proxy;
import net.ultragrav.command.UltraCommand;

public class CmdServerList extends UltraCommand {
    public CmdServerList() {
        addAlias("list");
    }

    @Override
    protected void perform() {
        tell("Instances:");
        for (Instance instance : MasterControl.getInstance().balanceManager.getInstances()) {
            tell("");
            tell("Name: " + instance.getName());
            tell("State: " + instance.getServerState());
            tell("Game Type: " + instance.getMode().parent.cleanName);
            tell("Game Mode: " + instance.getMode().cleanName);
            tell("Game State: " + instance.getGameState());
        }

        tell("Lobbies: ");
        for (Lobby lobby : MasterControl.getInstance().lobbyManager.getLobbies()) {
            tell("");
            tell("Name: " + lobby.serverInfo.name);
            tell("State: " + lobby.getServerState());
            tell("Game Type: " + (lobby.type != null ? lobby.type.cleanName : "Main Lobby"));
        }

        tell("Proxies: ");
        for (Proxy proxy : MasterControl.getInstance().proxyManager.getProxies()) {
            tell("");
            tell("Name: " + proxy.serverInfo.name);
            tell("State: " + proxy.getServerState());
        }
    }
}
