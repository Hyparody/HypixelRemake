package net.hypixel.util.collections.pairs;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class Septuplet<A, B, C, D, E, F, G> implements GravSerializable {
    private final A a;
    private final B b;
    private final C c;
    private final D d;
    private final E e;
    private final F f;
    private final G g;

    public Septuplet(GravSerializer serializer) {
        this.a = serializer.readObject();
        this.b = serializer.readObject();
        this.c = serializer.readObject();
        this.d = serializer.readObject();
        this.e = serializer.readObject();
        this.f = serializer.readObject();
        this.g = serializer.readObject();
    }

    public void serialize(GravSerializer serializer) {
        serializer.writeObject(a);
        serializer.writeObject(b);
        serializer.writeObject(c);
        serializer.writeObject(d);
        serializer.writeObject(e);
        serializer.writeObject(f);
        serializer.writeObject(g);
    }
}
