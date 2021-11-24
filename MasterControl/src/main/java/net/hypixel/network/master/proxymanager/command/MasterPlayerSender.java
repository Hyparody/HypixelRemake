package net.hypixel.network.master.proxymanager.command;

import net.hypixel.network.master.command.MasterCommandSender;

public interface MasterPlayerSender extends MasterCommandSender {
    @Override
    default boolean isPlayer() {
        return true;
    }
}
