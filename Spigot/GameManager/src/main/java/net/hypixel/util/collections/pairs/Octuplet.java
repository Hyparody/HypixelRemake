package net.hypixel.util.collections.pairs;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import net.ultragrav.serializer.GravSerializer;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class Octuplet<A, B, C, D, E, F, G, H> {
    private final A a;
    private final B b;
    private final C c;
    private final D d;
    private final E e;
    private final F f;
    private final G g;
    private final H h;

    public Octuplet(GravSerializer serializer) {
        this.a = serializer.readObject();
        this.b = serializer.readObject();
        this.c = serializer.readObject();
        this.d = serializer.readObject();
        this.e = serializer.readObject();
        this.f = serializer.readObject();
        this.g = serializer.readObject();
        this.h = serializer.readObject();
    }

    public void serialize(GravSerializer serializer) {
        serializer.writeObject(a);
        serializer.writeObject(b);
        serializer.writeObject(c);
        serializer.writeObject(d);
        serializer.writeObject(e);
        serializer.writeObject(f);
        serializer.writeObject(g);
        serializer.writeObject(h);
    }
}
