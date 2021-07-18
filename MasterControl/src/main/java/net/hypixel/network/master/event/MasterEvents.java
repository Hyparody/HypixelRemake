package net.hypixel.network.master.event;

import net.hypixel.network.util.ObjectSubscriptions;

public class MasterEvents extends ObjectSubscriptions<MasterEventHandler> {
    public static MasterEvents instance;

    public MasterEvents() {
        super(MasterEventHandler.class);
        instance = this;
    }
}
