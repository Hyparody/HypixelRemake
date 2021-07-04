package net.hypixel.network.api.priv.party;

import java.util.Objects;
import java.util.UUID;

public class PartyMember {
    public UUID id;
    public String name;

    public PartyMember(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PartyMember that = (PartyMember) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
