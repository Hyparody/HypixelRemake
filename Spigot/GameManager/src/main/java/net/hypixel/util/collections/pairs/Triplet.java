package net.hypixel.util.collections.pairs;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class Triplet<A, B, C> implements GravSerializable {
    private final A a;
    private final B b;
    private final C c;

    public Triplet(GravSerializer serializer) {
        this.a = serializer.readObject();
        this.b = serializer.readObject();
        this.c = serializer.readObject();
    }

    @Override
    public void serialize(GravSerializer serializer) {
        serializer.writeObject(a);
        serializer.writeObject(b);
        serializer.writeObject(c);
    }
}
