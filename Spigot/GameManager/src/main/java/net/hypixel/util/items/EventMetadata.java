package net.hypixel.util.items;

import net.hypixel.gamemanager.GameManager;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.metadata.FixedMetadataValue;

public abstract class EventMetadata extends FixedMetadataValue {
    public EventMetadata() {
        super(GameManager.instance, null);
        EventSubscriptions.instance.subscribe(this);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        EventSubscriptions.instance.unSubscribeAll(this);
    }
}
