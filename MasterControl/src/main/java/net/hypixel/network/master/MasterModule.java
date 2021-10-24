package net.hypixel.network.master;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class MasterModule {
    private MasterModuleManager parent;

    public Logger logger;
    public final String name;

    public MasterModule(MasterModuleManager parent, String name) {
        this.parent = parent;
        this.name = name;
        this.logger = LoggerFactory.getLogger(name);
    }

    void load() {
        onLoad();
    }

    public void onLoad() {}
    public void onEnable() {}
}
