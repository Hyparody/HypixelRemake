package net.hypixel.network.base;

import lombok.AllArgsConstructor;
import net.ultragrav.serializer.GravSerializer;

@AllArgsConstructor
public class ConnResponse {
    public long reqId;
    public GravSerializer data;
}
