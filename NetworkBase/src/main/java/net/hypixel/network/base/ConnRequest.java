package net.hypixel.network.base;

import java.util.function.Consumer;

public class ConnRequest {
    public long reqId;
    public String command;
    public Consumer<ConnResponse> callback;
}
