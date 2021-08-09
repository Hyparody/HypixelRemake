package net.hypixel.proxy;

import net.hypixel.network.base.control.MasterController;
import net.md_5.bungee.api.plugin.Plugin;

public class Proxy extends Plugin {

    private static Proxy instance;
    public static Proxy getInstance() {
        return instance;
    }

    public MasterController controller;

    public Proxy() {
        instance = this;
    }

    @Override
    public void onEnable() {
    }
}
