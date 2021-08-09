package net.hypixel.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public abstract class BaseConfig {
    public final String name;
    public final String ip;
    public final int port;
}
