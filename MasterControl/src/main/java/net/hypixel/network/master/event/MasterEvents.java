package net.hypixel.network.master.event;

import net.hypixel.network.util.ObjectSubscriptions;

public class MasterEvents extends ObjectSubscriptions<MasterEventHandler> {

    private static MasterEvents instance;

    public static MasterEvents getInstance() {
        return instance;
    }

    public MasterEvents() {
        super(MasterEventHandler.class);
        instance = this;
    }
}
