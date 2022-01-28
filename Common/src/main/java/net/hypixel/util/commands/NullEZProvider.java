package net.hypixel.util.commands;

import net.ultragrav.command.exception.CommandException;
import net.ultragrav.command.provider.EZProvider;
import net.ultragrav.command.wrapper.sender.UltraSender;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;

public class NullEZProvider<T> extends EZProvider<T> {
    public NullEZProvider(String name, Map<String, ? extends T> map) {
        super(name, map);
    }

    public T convert(String toConvert, UltraSender sender) throws CommandException {
        if (toConvert.equalsIgnoreCase("null")) return null;
        return super.convert(toConvert, sender);
    }
}
