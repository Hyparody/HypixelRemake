package net.hypixel.network.master.balance.group;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

public class IdentifiedQueuedGroup implements QueuedGroup {

    UUID id;
    Supplier<List<UUID>> getter;

    public IdentifiedQueuedGroup(Supplier<List<UUID>> getter, UUID id) {
        this.id = id;
        this.getter = getter;
    }

    @Override
    public List<UUID> getPlayers() {
        return getter.get();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IdentifiedQueuedGroup that = (IdentifiedQueuedGroup) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
