package net.hypixel.network.master.console;

import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.command.MasterCommandSender;
import net.ultragrav.chat.components.Component;
import net.ultragrav.chat.components.TextComponent;
import net.ultragrav.chat.converters.LegacyConverter;

import java.util.UUID;

public class MasterConsoleSender implements MasterCommandSender {
    @Override
    public Object getWrappedObject() {
        return this;
    }

    @Override
    public void sendMessage(Component component) {
        if (component instanceof TextComponent) {
            MasterControl.getInstance().logger.info(LegacyConverter.AMPERSAND.convert(component));
        }
    }

    @Override
    public boolean hasPermission(String s) {
        return true;
    }

    @Override
    public UUID getUniqueId() {
        return null;
    }
}
